#!/usr/bin/env bash
# Prints the pull-request scenario comment body on stdout.
# Usage: scenario-comment.sh [allure-results-dir]
#        scenario-comment.sh --empty none|missing
set -euo pipefail

empty=""
dir=""
if [ "${1:-}" = "--empty" ]; then
  empty=${2:?none or missing}
else
  dir=${1:-tests/target/allure-results}
fi

rows=$(mktemp)
trap 'rm -f "$rows"' EXIT
: > "$rows"

if [ -z "$empty" ] && [ -d "$dir" ]; then
  found=0
  for file in "$dir"/*-result.json; do
    [ -f "$file" ] || continue
    found=1
    jq -r '
      def method:
        ((.fullName // "") | split(".")) as $parts
        | if ($parts | length) >= 2 then ($parts[-2] + "#" + $parts[-1]) else empty end;
      (.status // "unknown") as $status
      | (if $status == "passed" then "passed"
         elif $status == "skipped" then "skipped"
         else "failed" end) as $bucket
      | (.name // "") as $name
      | (if $name == "" or $name == ((.fullName // "") | split(".")[-1]) then (method // $name) else $name end) as $label
      | [$bucket, $label] | @tsv
    ' "$file" >> "$rows"
  done
  if [ "$found" -eq 0 ]; then
    empty=missing
  fi
fi

passed=$(grep -c $'^passed\t' "$rows" || true)
failed=$(grep -c $'^failed\t' "$rows" || true)
skipped=$(grep -c $'^skipped\t' "$rows" || true)
ran=$((passed + failed + skipped))

cat <<EOF
### Changed scenarios

| Ran | Passed | Failed | Skipped |
| --- | --- | --- | --- |
| ${ran} | ${passed} | ${failed} | ${skipped} |
EOF

if [ "$empty" = "none" ]; then
  printf '\nNo new or updated scenarios.\n'
elif [ "$empty" = "missing" ]; then
  printf '\nTests did not report any scenarios.\n'
fi

print_section() {
  bucket=$1
  title=$2
  names=$(awk -F '\t' -v bucket="$bucket" '$1 == bucket { print $2 }' "$rows" | sort -u)
  if [ -z "$names" ]; then
    return
  fi
  printf '\n### %s\n\n' "$title"
  printf '%s\n' "$names"
}

print_section passed "Scenario selected"
print_section failed "Scenario failed"
print_section skipped "Scenario skipped"
