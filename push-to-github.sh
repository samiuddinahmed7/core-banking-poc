#!/usr/bin/env bash
# Creates a public GitHub repo and pushes this project to it.
#
# Prerequisites:
#   - GitHub CLI installed and authenticated:  https://cli.github.com/
#     Run once:   gh auth login
#   - Or, if you prefer, create the repo manually on github.com and follow
#     the manual instructions printed at the end.
#
# Usage:
#   chmod +x push-to-github.sh
#   ./push-to-github.sh <repo-name>          # default: core-banking-poc
#
set -euo pipefail

REPO_NAME="${1:-core-banking-poc}"
DESC="Simplified core banking POC: Spring Boot (System 1 gateway + System 2 core), React UI, SHA-256 PIN hashing, AES-256 card encryption, role-based monitoring."

cd "$(dirname "$0")"

if [ ! -d .git ]; then
  echo "Initializing git repo..."
  git init -b main
  git add -A
  git commit -m "Initial commit: core banking POC"
fi

if command -v gh >/dev/null 2>&1; then
  echo "Using GitHub CLI to create public repo: $REPO_NAME"
  gh repo create "$REPO_NAME" --public --description "$DESC" --source=. --remote=origin --push
  echo ""
  echo "Done. URL:"
  gh repo view --json url -q .url
  echo ""
  echo "Share this URL with the hiring manager."
else
  echo "GitHub CLI (gh) not found."
  echo ""
  echo "Manual steps:"
  echo "  1. Create a new public repo on https://github.com/new named '$REPO_NAME'."
  echo "  2. Run:"
  echo "       git remote add origin https://github.com/<your-username>/$REPO_NAME.git"
  echo "       git push -u origin main"
  echo "  3. Then share the repo URL."
fi
