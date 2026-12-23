#!/usr/bin/env bash
# Checks that the files every version branch shares are the same on all of
# them: the workflows, build-logic, the README, the git rules, the Gradle
# wrapper... A branch may differ from the others only in what its Minecraft
# version needs, listed in PER_VERSION below.
#
#   scripts/check-branches.sh               the branches in the default branch's
#                                           .github/dependabot.yml
#   scripts/check-branches.sh A B           those branches
#   scripts/check-branches.sh --diff [...]  and print the differences
#
# Compares the local branches, as they would be pushed, with the one checked
# out. Exits with 1 if a shared file differs. On Windows, run it in Git Bash.
set -euo pipefail

# What a branch may change for its Minecraft version, as git pathspecs:
# gradle.properties, the build scripts of the modules (plugins, mappings,
# run types) and their sources and metadata (Minecraft's API changes).
# Everything else must be the same on every branch.
PER_VERSION=(
  ':(exclude)gradle.properties'
  ':(exclude)build.gradle'
  ':(exclude)common/build.gradle'
  ':(exclude)fabric/build.gradle'
  ':(exclude)neoforge/build.gradle'
  ':(exclude)common/src'
  ':(exclude)fabric/src'
  ':(exclude)neoforge/src'
  # Custom Gear only, not in the template: the docs, the test packs and the
  # README describe what each version supports (Accessories exists only up
  # to 1.21.1), and the licenses list the third-party assets that version
  # ships.
  ':(exclude)docs'
  ':(exclude)testpack'
  ':(exclude)README.md'
  ':(exclude)README_ES.md'
  ':(exclude)LICENSE'
  ':(exclude)THIRD_PARTY_LICENSES'
  # GitHub reads these two from the default branch only, so only it has them.
  ':(exclude).github/dependabot.yml'
  ':(exclude).github/ISSUE_TEMPLATE'
)

show_diff=false
if [ "${1:-}" = "--diff" ]; then
  show_diff=true
  shift
fi

cd "$(git rev-parse --show-toplevel)"
base=$(git symbolic-ref --short -q HEAD || git rev-parse --short HEAD)

branches=()
if [ $# -gt 0 ]; then
  branches=("$@")
else
  # Every target-branch in dependabot.yml: the version branches, whatever
  # they are called. Only the default branch has the file. git clone records
  # which one that is; without it, the branch checked out has to have it.
  default=$(git symbolic-ref --short -q refs/remotes/origin/HEAD || true)
  default=${default#origin/}
  while IFS= read -r branch; do
    branches+=("$branch")
  done < <(git grep -h "target-branch:" "${default:-$base}" -- .github/dependabot.yml \
    | sed -nE 's/^[[:space:]]*target-branch:[[:space:]]*"?([^"#[:space:]]+)"?.*/\1/p' | sort -u)
fi
[ ${#branches[@]} -gt 0 ] || { echo "No branches to check: name them, or list them in .github/dependabot.yml."; exit 2; }

status=0
compared=0
for branch in "${branches[@]}"; do
  [ "$branch" = "$base" ] && continue
  compared=$((compared + 1))
  if ! git rev-parse --verify -q "refs/heads/$branch" > /dev/null; then
    echo "$branch: no such local branch"
    status=1
    continue
  fi
  files=$(git diff --name-only "$base" "$branch" -- . "${PER_VERSION[@]}")
  if [ -z "$files" ]; then
    echo "$branch: same as $base"
  else
    echo "$branch: differs from $base in"
    sed 's/^/  /' <<< "$files"
    if $show_diff; then
      git --no-pager diff "$base" "$branch" -- . "${PER_VERSION[@]}"
    fi
    status=1
  fi
done
if [ $compared -eq 0 ]; then
  echo "$base is the only branch to check: nothing to compare it with."
fi
exit $status
