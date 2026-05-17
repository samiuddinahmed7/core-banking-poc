# Pushing to GitHub

You have three options. The first is fastest.

## Option A: GitHub CLI (one command)

Install `gh` from https://cli.github.com/, authenticate once, then:

```bash
cd core-banking-poc
chmod +x push-to-github.sh
./push-to-github.sh core-banking-poc
```

The script will:
1. Initialize git (if not already).
2. Create a public repo on your GitHub account named `core-banking-poc`.
3. Push the code.
4. Print the URL to share with the hiring manager.

## Option B: Manual

```bash
cd core-banking-poc
git init -b main
git add -A
git commit -m "Initial commit: core banking POC"
# Create a public repo at https://github.com/new (do not initialize with README)
git remote add origin https://github.com/<your-username>/core-banking-poc.git
git push -u origin main
```

Then visit `https://github.com/<your-username>/core-banking-poc` and confirm Visibility is Public under Settings.

## Option C: Web upload

If you do not want to use git locally, you can drag the entire `core-banking-poc/` folder into GitHub's web upload UI after creating a public repository. This is slower for many files but works without any CLI tools.

## Sharing with the hiring manager

The repo URL will look like:

```
https://github.com/<your-username>/core-banking-poc
```

A suggested email body:

```
Hi <name>,

I have completed the core banking POC. The repository is here:
https://github.com/<your-username>/core-banking-poc

The README explains the architecture and how to run the two Spring Boot services and the React UI locally. Demo accounts and example curl requests are included.

Happy to walk you through it.

Best,
Sami
```
