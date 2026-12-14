# Jxmps Patcher: runs as root. Usage: sh patch.sh status|install|restore [mod.so]
# Output: KEY=VALUE lines, then "OK" or "ERR <reason>".
PKG=com.BigBoxVR.PopulationONE
CTX=u:object_r:apk_data_file:s0
MARK="jxmps JNI_OnLoad"

fail() { echo "ERR $1"; exit 1; }

APK=""
for u in "" "--user 0" "--user 10" "--user current"; do
  APK=$(pm path $u $PKG 2>/dev/null | head -n 1 | sed 's/^package://')
  [ -n "$APK" ] && break
done
if [ -z "$APK" ]; then
  [ "$1" = "status" ] && { echo "game=missing"; echo OK; exit 0; }
  fail "Population 1 is not installed"
fi
LIB="${APK%/*}/lib/arm64"

modded() { grep -q "$MARK" "$1" 2>/dev/null; }
same() { [ "$(md5sum < "$1")" = "$(md5sum < "$2")" ]; }
fixperm() { chmod 755 "$1" && chown system:system "$1" && chcon "$CTX" "$1"; }

case "$1" in
status)
  echo "game=ok"
  echo "version=$(dumpsys package $PKG | grep -m 1 versionName | sed 's/.*versionName=//')"
  [ -f "$LIB/libmain.so" ] || { echo "libdir=missing"; echo OK; exit 0; }
  [ -f "$LIB/libmain_orig.so" ] && echo "backup=yes" || echo "backup=no"
  modded "$LIB/libmain.so" && echo "modded=yes" || echo "modded=no"
  if [ -n "$2" ] && [ -f "$2" ]; then same "$LIB/libmain.so" "$2" && echo "current=yes" || echo "current=no"; fi
  echo OK
  ;;
install)
  MOD="$2"
  [ -f "$MOD" ] || fail "bundled mod file not found"
  modded "$MOD" || fail "bundled mod file is not Jxmps"
  [ -f "$LIB/libmain.so" ] || fail "game library folder not found ($LIB)"
  am force-stop $PKG
  if [ ! -f "$LIB/libmain_orig.so" ]; then
    modded "$LIB/libmain.so" && fail "libmain.so is already modded but its stock backup is missing - reinstall Population 1, then patch again"
    cp "$LIB/libmain.so" "$LIB/libmain_orig.so" || fail "could not back up the stock loader"
  fi
  fixperm "$LIB/libmain_orig.so" || fail "could not set permissions on the backup"
  cp "$MOD" "$LIB/libmain.so" || fail "could not copy the mod into the game"
  fixperm "$LIB/libmain.so" || fail "could not set permissions on the mod"
  same "$LIB/libmain.so" "$MOD" || fail "copy verification failed"
  am force-stop $PKG
  echo OK
  ;;
restore)
  [ -f "$LIB/libmain_orig.so" ] || fail "no stock backup found - the game is probably already stock"
  am force-stop $PKG
  cp "$LIB/libmain_orig.so" "$LIB/libmain.so" || fail "could not restore the stock loader"
  fixperm "$LIB/libmain.so" || fail "could not set permissions"
  same "$LIB/libmain.so" "$LIB/libmain_orig.so" || fail "restore verification failed"
  rm -f "$LIB/libmain_orig.so"
  am force-stop $PKG
  echo OK
  ;;
*)
  fail "unknown command: $1"
  ;;
esac
