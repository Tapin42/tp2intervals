#!/bin/bash
# Wrapper to ensure Node 18+ is used (required for ESM).
# Prefers Homebrew node, then nvm 18+, then PATH.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

NODE=""
# 1. Prefer Homebrew node (common on macOS)
for candidate in /opt/homebrew/bin/node /usr/local/bin/node; do
  if [ -x "$candidate" ]; then
    VER=$("$candidate" -e "console.log(parseInt(process.versions.node.split('.')[0]))" 2>/dev/null || echo "0")
    if [ "$VER" -ge 18 ] 2>/dev/null; then
      NODE="$candidate"
      break
    fi
  fi
done

# 2. Try nvm for Node 18+
if [ -z "$NODE" ] && [ -s "$HOME/.nvm/nvm.sh" ]; then
  . "$HOME/.nvm/nvm.sh"
  for v in 22 21 20 19 18; do
    if nvm use "$v" 2>/dev/null; then
      NODE="node"
      break
    fi
  done
fi

# 3. Fall back to PATH
if [ -z "$NODE" ]; then
  NODE="node"
fi

# Require Node 18+
NODE_VER=$("$NODE" -e "console.log(parseInt(process.versions.node.split('.')[0]))" 2>/dev/null || echo "0")
if [ "$NODE_VER" -lt 18 ] 2>/dev/null; then
  echo "Node 18+ required (found $("$NODE" -v 2>/dev/null || echo 'unknown')). Install via: brew install node  OR  nvm install 18" >&2
  exit 1
fi

exec "$NODE" "$SCRIPT_DIR/dist/index.js"
