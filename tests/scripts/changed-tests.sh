#!/usr/bin/env bash
# Prints a comma-separated Surefire -Dtest list on stdout.
# Classification goes to stderr. An empty stdout means nothing to run.
set -euo pipefail

root=$(cd "$(dirname "$0")/../.." && pwd)
cd "$root"

base_ref=${BASE_REF:?BASE_REF is required}
diff_file=$(mktemp)
trap 'rm -f "$diff_file"' EXIT

git diff -U0 --no-prefix "origin/${base_ref}...HEAD" -- 'tests/src/test/java/**/*Test.java' > "$diff_file"
if [ ! -s "$diff_file" ]; then
  exit 0
fi

if [ -z "${GEMINI_API_KEY:-}" ]; then
  echo "GEMINI_API_KEY is not set" >&2
  exit 1
fi

prompt=$(cat "$root/tests/scripts/changed-tests-prompt.txt")
labeled=$(mktemp)
index=$(mktemp)
request=$(mktemp)
body=$(mktemp)
trap 'rm -f "$diff_file" "$labeled" "$index" "$request" "$body"' EXIT

awk '
function method_name(line,    name) {
  if (line ~ /;[[:space:]]*$/) return ""
  if (match(line, /^[[:space:]]*((public|protected|private|static|final|synchronized|native|abstract|default)[[:space:]]+)*[A-Za-z_][A-Za-z0-9_<>,.?[:space:]]+[[:space:]]+[A-Za-z_][A-Za-z0-9_]*[[:space:]]*\([^;]*\)[[:space:]]*\{?[[:space:]]*$/)) {
    name = line
    sub(/[[:space:]]*\(.*/, "", name)
    sub(/^.*[[:space:]]/, "", name)
    if (name ~ /^(if|for|while|switch|catch|return)$/) return ""
    return name
  }
  return ""
}

function reset_file() {
  nlines = 0
  nmethods = 0
  delete lines
  delete sig_line
  delete sig_name
  delete header_line
  delete is_test
  delete helper_changed
}

function load_file(path,    line, name, i, j) {
  reset_file()
  while ((getline line < path) > 0) {
    nlines++
    lines[nlines] = line
    name = method_name(line)
    if (name != "") {
      sig_line[nmethods] = nlines
      sig_name[nmethods] = name
      nmethods++
    }
  }
  close(path)
  for (i = 0; i < nmethods; i++) {
    j = sig_line[i]
    while (j > 1) {
      if (lines[j - 1] ~ /^[[:space:]]*$/) { j--; continue }
      if (lines[j - 1] ~ /^[[:space:]]*@/) {
        if (lines[j - 1] ~ /^[[:space:]]*@Test([[:space:]]*\(.*\))?[[:space:]]*$/) is_test[sig_name[i]] = 1
        j--
        continue
      }
      break
    }
    header_line[i] = j
  }
}

function class_name(path,    line, name) {
  while ((getline line < path) > 0) {
    if (match(line, /^[[:space:]]*((public|protected|private)[[:space:]]+)?((abstract|final)[[:space:]]+)?class[[:space:]]+[A-Za-z_][A-Za-z0-9_]*/)) {
      name = line
      sub(/^.*class[[:space:]]+/, "", name)
      sub(/[^A-Za-z0-9_].*$/, "", name)
      close(path)
      return name
    }
  }
  close(path)
  name = path
  sub(/^.*\//, "", name)
  sub(/\.java$/, "", name)
  return name
}

function enclosing(line_no,    i, best, best_header) {
  best = ""
  best_header = 0
  for (i = 0; i < nmethods; i++) {
    if (header_line[i] <= line_no && header_line[i] >= best_header) {
      best = sig_name[i]
      best_header = header_line[i]
    }
  }
  return best
}

function basename_class(path,    name) {
  name = path
  sub(/^.*\//, "", name)
  sub(/\.java$/, "", name)
  return name
}

function start_hunk(line,    rest, parts, new_spec) {
  rest = line
  sub(/^@@ -/, "", rest)
  sub(/ @@.*/, "", rest)
  split(rest, parts, " ")
  new_spec = parts[2]
  sub(/^\+/, "", new_spec)
  if (index(new_spec, ",")) {
    new_count = new_spec
    sub(/^[^,]*,/, "", new_count)
    sub(/,.*/, "", new_spec)
    new_start = new_spec + 0
    new_count = new_count + 0
  } else {
    new_start = new_spec + 0
    new_count = 1
  }
  hunk_body = ""
  in_hunk = 1
}

function on_head(name,    i) {
  for (i = 0; i < nmethods; i++) if (sig_name[i] == name) return 1
  return 0
}

function calls_helper(body, helper,    rest, pos, prev) {
  rest = body
  while ((pos = index(rest, helper "(")) > 0) {
    prev = (pos == 1) ? "" : substr(rest, pos - 1, 1)
    if (prev !~ /[A-Za-z0-9_]/) return 1
    rest = substr(rest, pos + length(helper))
  }
  return 0
}

function emit_section(method, body) {
  if (body == "") return
  if (method == "") printf "%s\n", current_class > labeled_path
  else printf "%s#%s\n", current_class, method > labeled_path
  printf "%s", body > labeled_path
  if (body !~ /\n$/) printf "\n" > labeled_path
  printf "\n" > labeled_path
  if (method != "" && on_head(method) && !(method in is_test)) helper_changed[method] = 1
}

function annotation_only(body,    n, i, line) {
  n = split(body, line, "\n")
  for (i = 1; i <= n; i++) {
    if (line[i] == "") continue
    if (line[i] !~ /^[+-][[:space:]]*$/ && line[i] !~ /^[+-][[:space:]]*@/) return 0
  }
  return 1
}

function flush_hunk(    n, i, line, raw, decl, section, method, probe) {
  if (!in_hunk) return
  probe = new_start
  if (new_count == 0 && probe > 1) probe = probe - 1
  method = enclosing(probe)
  section = ""
  n = split(hunk_body, line, "\n")
  if (hunk_body !~ /\n$/) n++
  for (i = 1; i <= n; i++) {
    raw = line[i]
    if (raw == "" && i == n) continue
    decl = ""
    if (raw ~ /^[+-]/) decl = method_name(substr(raw, 2))
    if (decl != "" && section != "" && !annotation_only(section)) {
      emit_section(method, section)
      section = ""
    }
    if (decl != "") method = decl
    section = section raw "\n"
  }
  emit_section(method, section)
  in_hunk = 0
  hunk_body = ""
}

function flush_index(    i, helper, test_name, body, start, end) {
  if (current_path == "" || current_exists != 1) return
  printf "%s %s\n", current_class, current_path > index_path
  for (i = 0; i < nmethods; i++) {
    if (sig_name[i] in is_test) printf "@Test %s\n", sig_name[i] > index_path
  }
  for (helper in helper_changed) {
    printf "helper %s\n", helper > index_path
    for (i = 0; i < nmethods; i++) {
      if (!(sig_name[i] in is_test)) continue
      start = sig_line[i]
      end = (i + 1 < nmethods) ? header_line[i + 1] - 1 : nlines
      body = ""
      for (j = start; j <= end; j++) body = body lines[j] "\n"
      if (calls_helper(body, helper)) printf "calls %s -> %s\n", sig_name[i], helper > index_path
    }
  }
  printf "\n" > index_path
}

function begin_file(path) {
  flush_hunk()
  flush_index()
  current_path = path
  delete helper_changed
  if (path != "/dev/null" && (getline _probe < path) >= 0) {
    close(path)
    current_exists = 1
    load_file(path)
    current_class = class_name(path)
  } else {
    close(path)
    current_exists = 0
    reset_file()
    current_class = basename_class(path)
  }
}

BEGIN {
  labeled_path = labeled
  index_path = indexfile
  in_hunk = 0
  current_path = ""
}

/^diff --git / {
  begin_file($4)
  next
}

/^--- / || /^\+\+\+ / || /^index / || /^new file / || /^deleted file / || /^old mode / || /^new mode / || /^similarity / || /^rename / || /^Binary / {
  next
}

/^@@ / {
  flush_hunk()
  start_hunk($0)
  next
}

in_hunk && /^\+/ && !/^\+\+\+/ {
  hunk_body = hunk_body $0 "\n"
  next
}

in_hunk && /^-/ && !/^---/ {
  hunk_body = hunk_body $0 "\n"
  next
}

in_hunk && /^\\/ {
  next
}

END {
  flush_hunk()
  flush_index()
}
' -v labeled="$labeled" -v indexfile="$index" "$diff_file"

jq -n \
  --rawfile prompt <(printf '%s\n\nGit diff:\n' "$prompt"; cat "$labeled"; printf '\nTest index:\n'; cat "$index") \
  '{
    contents: [{ role: "user", parts: [{ text: $prompt }] }],
    generationConfig: {
      temperature: 0,
      responseMimeType: "application/json",
      responseSchema: {
        type: "OBJECT",
        properties: {
          new: { type: "ARRAY", items: { type: "STRING" } },
          updated: { type: "ARRAY", items: { type: "STRING" } }
        },
        required: ["new", "updated"]
      }
    }
  }' > "$request"

url="https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"
attempt=1
while true; do
  http_code=$(curl -sS -o "$body" -w "%{http_code}" \
    --max-time 60 \
    -H "Content-Type: application/json" \
    -H "x-goog-api-key: ${GEMINI_API_KEY}" \
    --data-binary @"$request" \
    "$url") || {
      echo "Gemini request failed" >&2
      exit 1
    }
  if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
    break
  fi
  if [ "$attempt" -lt 2 ] && { [ "$http_code" = "429" ] || [ "$http_code" -ge 500 ]; }; then
    echo "Gemini returned HTTP ${http_code}; retrying once" >&2
    attempt=2
    sleep 2
    continue
  fi
  echo "Gemini returned HTTP ${http_code}" >&2
  exit 1
done

text=$(jq -er '.candidates[0].content.parts[0].text' "$body") || {
  echo "Gemini response did not include text" >&2
  exit 1
}

parsed=$(printf '%s' "$text" | jq -e 'select(type == "object") | select(.new | type == "array") | select(.updated | type == "array") | select(all(.new[], .updated[]; type == "string"))') || {
  echo "Gemini response was not {\"new\":[],\"updated\":[]}" >&2
  exit 1
}

echo "new: $(printf '%s' "$parsed" | jq -c '.new')" >&2
echo "updated: $(printf '%s' "$parsed" | jq -c '.updated')" >&2

selectors=$(printf '%s' "$parsed" | jq -r '[.new[], .updated[]] | reduce .[] as $item ([]; if index($item) then . else . + [$item] end) | .[]')
mkdir -p tests/target
selected_file=tests/target/selected-tests.txt
: > "$selected_file"
if [ -z "$selectors" ]; then
  exit 0
fi

comma=""
while IFS= read -r selector; do
  if ! printf '%s' "$selector" | grep -Eq '^[A-Za-z_][A-Za-z0-9_]*#[A-Za-z_][A-Za-z0-9_]*$'; then
    echo "Invalid selector: ${selector}" >&2
    exit 1
  fi
  printf '%s\n' "$selector" >> "$selected_file"
  printf '%s%s' "$comma" "$selector"
  comma=,
done <<< "$selectors"
printf '\n'
