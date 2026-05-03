#!/usr/bin/env bash
# Tighten branch protection on develop and main:
# 1) Enforce rules for repository administrators (same as "Do not allow bypassing" in the UI).
# 2) Clear users/teams/apps allowed to bypass pull request requirements.
#
# Usage:
#   export GITHUB_TOKEN=ghp_...   # classic PAT: repo scope; or fine-grained: Administration r/w
#   ./scripts/enable-strict-branch-protection.sh
#
# Optional: GITHUB_OWNER, GITHUB_REPO, PROTECTED_BRANCHES (space-separated)

set -euo pipefail

OWNER="${GITHUB_OWNER:-gentleman10}"
REPO="${GITHUB_REPO:-ShashankTrading}"
BRANCHES="${PROTECTED_BRANCHES:-develop main}"
TOKEN="${GITHUB_TOKEN:?Set GITHUB_TOKEN (see script header)}"

for BR in $BRANCHES; do
  echo "== Branch: $BR =="

  echo "Enforcing protection for admins (POST .../protection/enforce_admins)..."
  curl -f -sS -X POST \
    -H "Accept: application/vnd.github+json" \
    -H "Authorization: Bearer ${TOKEN}" \
    -H "X-GitHub-Api-Version: 2022-11-28" \
    "https://api.github.com/repos/${OWNER}/${REPO}/branches/${BR}/protection/enforce_admins"
  echo ""

  echo "Clearing bypass allowances (PATCH .../required_pull_request_reviews)..."
  if ! curl -f -sS -X PATCH \
    -H "Accept: application/vnd.github+json" \
    -H "Authorization: Bearer ${TOKEN}" \
    -H "X-GitHub-Api-Version: 2022-11-28" \
    -H "Content-Type: application/json" \
    "https://api.github.com/repos/${OWNER}/${REPO}/branches/${BR}/protection/required_pull_request_reviews" \
    -d '{"bypass_pull_request_allowances":{"users":[],"teams":[],"apps":[]}}'; then
    echo "(PATCH failed — often means pull request reviews are not enabled on this branch yet. Enable them in Settings → Branches, then re-run.)"
  fi
  echo ""
done

echo "Done. Verify: Settings → Branches → edit rule →"
echo "  'Do not allow bypassing the above settings' ON; bypass actors list empty."
