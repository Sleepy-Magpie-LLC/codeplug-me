# Puts the debug CLI on PATH as `codeplugme-cli`, trimming wide help lines.
_bin="$PWD/target/debug/codeplugme-cli"
codeplugme-cli() { "$_bin" "$@" 2>&1 | head -13 | cut -c1-100; }
