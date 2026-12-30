# Git

<br />

## 1.0 - Initial Setup

| Command | Purpose |
| :--- | :--- |
| `git config --global user.name "<name>"` | Sets global author name. |
| `git config --global user.email "<email>"` | Sets global author email. |
| `git config --global init.defaultBranch main` | Sets default branch name to `main`. |
| `git config --list` | Views current Git configuration. |

<br />

## 2.0 - Start a Repository

| Command | Purpose |
| :--- | :--- |
| `git init` | Initializes a new Git repository in the current directory. |
| `git clone <repoUrl>` | Clones an existing remote repository. |

<br />

## 3.0 - Daily Workflow

| Command | Purpose |
| :--- | :--- |
| `git status` | Shows working tree status (modified, staged, untracked). |
| `git add <file>` | Stages a specific file for commit. |
| `git add .` | Stages all changes in the current directory. |
| `git commit -m "<message>"` | Commits staged changes with a message. |
| `git push` | Pushes local commits to the tracked remote branch. |
| `git push -u origin <branch>` | Pushes a new branch and sets upstream tracking. |
| `git pull` | Fetches and merges changes from remote. |
| `git fetch` | Downloads remote changes without merging. |

<br />

## 4.0 - Branching & Merging

| Command | Purpose |
| :--- | :--- |
| `git branch` | Lists local branches. |
| `git branch -a` | Lists local and remote branches. |
| `git switch <branch>` | Switches to an existing branch. |
| `git switch -c <newBranch>` | Creates and switches to a new branch. |
| `git merge <branch>` | Merges `<branch>` into the current branch. |
| `git branch -d <branch>` | Deletes a merged local branch. |
| `git branch -D <branch>` | Force-deletes a local branch. |

<br />

## 5.0 - History & Diff

| Command | Purpose |
| :--- | :--- |
| `git log --oneline --graph --all` | Shows a compact commit graph. |
| `git diff` | Shows unstaged changes. |
| `git diff --staged` | Shows staged changes. |
| `git show <commitHash>` | Shows details of a specific commit. |

<br />

## 6.0 - Undo & Stash

| Command | Purpose |
| :--- | :--- |
| `git restore <file>` | Discards unstaged changes in a file. |
| `git restore --staged <file>` | Unstages a file while keeping changes in the working directory. |
| `git reset --soft HEAD~1` | Undoes the last commit and keeps changes staged. |
| `git reset --hard HEAD~1` | Undoes the last commit and discards all changes (**use with caution**). |
| `git revert <commitHash>` | Creates a new commit that reverses a previous commit. |
| `git stash` | Temporarily saves uncommitted changes. |
| `git stash pop` | Re-applies and removes the latest stash. |
| `git stash list` | Lists all saved stashes. |

<br />

## 7.0 - Remote Management

| Command | Purpose |
| :--- | :--- |
| `git remote -v` | Lists configured remotes and URLs. |
| `git remote add origin <repoUrl>` | Links local repo to a remote repository. |
| `git remote set-url origin <repoUrl>` | Updates the remote URL. |

<br />

## 8.0 - Commit Message Format (Conventional Commits)

- **Basic Format**: `<type>(<scope>): <subject>`

| Type | Purpose |
| :--- | :--- |
| `feat` | Adds a new feature. |
| `fix` | Fixes a bug. |
| `docs` | Documentation or README changes only. |
| `style` | Formatting changes (spaces, semicolons, etc.) with no logic change. |
| `refactor` | Code restructure without adding features or fixing bugs. |
| `perf` | Performance improvement. |
| `test` | Adds or updates tests. |
| `chore` | Maintenance, folder reorganization, or miscellaneous updates. |
| `build` | Build system or external dependency changes. |
| `ci` | CI/CD configuration changes. |
| `revert` | Reverts a previous commit. |

<br />

- **Tips**:
  - Keep `<subject>` concise (<= 50 chars), lowercase, and with no trailing period.
  - Use imperative mood: `add login page` instead of `added login page`.
  - `<scope>` is optional, e.g. `feat(auth): add Google login`.
  - Add `!` for breaking changes, e.g. `feat(api)!: change response format`.

- **Examples**:
  - `docs: add Git and Capacitor notes`
  - `chore: move Flutter into 02 - Cross Platform Development`
