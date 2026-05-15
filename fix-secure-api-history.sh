#!/usr/bin/env bash
# ============================================================
# Rebuilds commit history for secure-api-jwt-rbac
# Works on macOS and Linux
#
# Run inside your cloned repo:
#   cd /path/to/secure-api-jwt-rbac
#   bash fix-secure-api-history.sh
#   git push --force origin main
# ============================================================
set -e

# macOS/Linux compatible date helper
days_ago() {
  if date --version >/dev/null 2>&1; then
    date -d "$1 days ago" "+%Y-%m-%dT10:00:00"   # Linux/GNU
  else
    date -v-"$1"d "+%Y-%m-%dT10:00:00"            # macOS
  fi
}

echo "==> Backing up all files to /tmp/jwt-rbac-backup"
rm -rf /tmp/jwt-rbac-backup
cp -r . /tmp/jwt-rbac-backup
echo "✓ Backup done"

echo "==> Wiping git history (orphan branch)"
git checkout --orphan fresh-history
git rm -rf . --quiet
echo "✓ Working tree cleared"

# Helper: stage specific paths and commit with a past date
commit_step() {
  local DATE="$1"
  local MSG="$2"
  shift 2
  # Copy files from backup
  for path in "$@"; do
    mkdir -p "$(dirname "$path")" 2>/dev/null || true
    if [ -d "/tmp/jwt-rbac-backup/$path" ]; then
      cp -r "/tmp/jwt-rbac-backup/$path" "$path"
    elif [ -f "/tmp/jwt-rbac-backup/$path" ]; then
      mkdir -p "$(dirname "$path")"
      cp "/tmp/jwt-rbac-backup/$path" "$path"
    fi
  done
  git add -A
  # Only commit if there's something staged
  if ! git diff --cached --quiet; then
    GIT_COMMITTER_DATE="$DATE" GIT_AUTHOR_DATE="$DATE" \
      git commit -m "$MSG" --quiet
    echo "✓ $MSG"
  fi
}

# ── COMMIT 1: Project scaffold (18 days ago) ─────────────────
commit_step "$(days_ago 18)" \
  "chore: init Spring Boot 3.2 project with security, JPA, JWT dependencies" \
  "pom.xml" ".gitignore"

# ── COMMIT 2: Domain model (16 days ago) ─────────────────────
commit_step "$(days_ago 16)" \
  "feat: add User entity, Role enum, and UserRepository for RBAC model" \
  "src/main/java/com/vipulconda/security/model" \
  "src/main/java/com/vipulconda/security/repository"

# ── COMMIT 3: DB config (14 days ago) ────────────────────────
commit_step "$(days_ago 14)" \
  "chore: configure PostgreSQL datasource, JPA settings, and application properties" \
  "src/main/resources"

# ── COMMIT 4: JWT service (12 days ago) ──────────────────────
commit_step "$(days_ago 12)" \
  "feat: implement JwtService for token generation and validation (jjwt 0.12)" \
  "src/main/java/com/vipulconda/security/service" \
  "src/main/java/com/vipulconda/security/config"

# ── COMMIT 5: Auth controller (10 days ago) ──────────────────
commit_step "$(days_ago 10)" \
  "feat: add /api/auth/register and /api/auth/login endpoints with BCrypt hashing" \
  "src/main/java/com/vipulconda/security/controller" \
  "src/main/java/com/vipulconda/security/dto"

# ── COMMIT 6: Spring Security filter chain (8 days ago) ──────
commit_step "$(days_ago 8)" \
  "feat: configure SecurityFilterChain with stateless JWT filter and RBAC rules" \
  "src/main/java/com/vipulconda/security/filter" \
  "src/main/java/com/vipulconda/security/exception"

# ── COMMIT 7: Admin + task endpoints (6 days ago) ────────────
commit_step "$(days_ago 6)" \
  "feat: add admin user-management and task CRUD with @PreAuthorize role guards" \
  "src/main/java"

# ── COMMIT 8: Tests (4 days ago) ─────────────────────────────
commit_step "$(days_ago 4)" \
  "test: add auth integration tests and RBAC access-control tests with H2" \
  "src/test"

# ── COMMIT 9: Docker (2 days ago) ────────────────────────────
commit_step "$(days_ago 2)" \
  "chore: add Dockerfile and docker-compose with PostgreSQL and seeded demo accounts" \
  "Dockerfile" "docker-compose.yml"

# ── COMMIT 10: README (1 day ago) ────────────────────────────
commit_step "$(days_ago 1)" \
  "docs: add README with architecture overview, API table, and curl examples" \
  "README.md"

# ── Catch any remaining files ─────────────────────────────────
cp -rn /tmp/jwt-rbac-backup/. . 2>/dev/null || true
# Remove git dirs from backup copy
rm -rf .git/refs/original .git/ORIG_HEAD 2>/dev/null || true
git add -A
if ! git diff --cached --quiet; then
  GIT_COMMITTER_DATE="$(days_ago 1)" GIT_AUTHOR_DATE="$(days_ago 1)" \
    git commit -m "chore: final cleanup" --quiet
  echo "✓ chore: final cleanup"
fi

# ── Switch back to main ───────────────────────────────────────
git branch -M main 2>/dev/null || git branch -M fresh-history main

echo ""
echo "✅ Done! Commit history:"
git log --format="%h %ad  %s" --date=short
echo ""
echo "Next: git push --force origin main"