#!/usr/bin/env bash
# Pasang icon dan banner ke resource Android.
# Urutan sumber: file di folder branding/ (icon.png|jpg, banner.png|jpg) -> link langsung ImgBB -> placeholder polos.
# Icon dipotong tengah jadi 1:1, banner dilebarin ke 1280px. Jalanin dari mana aja: bash scripts/branding.sh
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
RES="$ROOT/app/src/main/res"
ICON_URL="${ICON_URL:-https://i.ibb.co/vCchmLzM/62596ca64f6f7b27a9dbc17317163c8d.jpg}"
BANNER_URL="${BANNER_URL:-https://i.ibb.co/nq7sp4pZ/8d5536f15faa4e06124c4bfe6cb1d9ac.jpg}"
DENS="mdpi:48 hdpi:72 xhdpi:96 xxhdpi:144 xxxhdpi:192"
TMP="$(mktemp -d)"
IM="$(command -v magick || command -v convert || true)"
if [ -z "$IM" ]; then echo "[branding] ImageMagick nggak ada."; exit 0; fi

mkdir -p "$RES/drawable-nodpi"
for d in $DENS; do mkdir -p "$RES/mipmap-${d%%:*}"; done

# $1 = pola file lokal, $2 = url, $3 = output sementara
get() {
  local f; f="$(ls $1 2>/dev/null | head -1)"
  if [ -n "$f" ]; then cp "$f" "$3"; echo "[branding] pake file lokal: $f"; return 0; fi
  if curl -fsSL --max-time 30 "$2" -o "$3"; then echo "[branding] kedownload: $2"; return 0; fi
  echo "[branding] gagal ambil $2"; return 1
}

if get "$ROOT/branding/icon.*" "$ICON_URL" "$TMP/icon"; then
  for d in $DENS; do
    n="${d%%:*}"; s="${d##*:}"
    if "$IM" "$TMP/icon[0]" -resize "${s}x${s}^" -gravity center -extent "${s}x${s}" "$TMP/ic_$n.png"; then
      cp "$TMP/ic_$n.png" "$RES/mipmap-$n/ic_launcher.png"
      cp "$TMP/ic_$n.png" "$RES/mipmap-$n/ic_launcher_round.png"
    else echo "[branding] icon bukan gambar valid, dilewat."; break; fi
  done
fi

if get "$ROOT/branding/banner.*" "$BANNER_URL" "$TMP/banner"; then
  "$IM" "$TMP/banner[0]" -resize 1280x "$TMP/banner.png" && cp "$TMP/banner.png" "$RES/drawable-nodpi/banner.png" \
    || echo "[branding] banner bukan gambar valid, dilewat."
fi

# placeholder polos kalo masih ada yang kosong, biar build nggak pernah gagal gara-gara gambar
for d in $DENS; do
  n="${d%%:*}"; s="${d##*:}"
  if [ ! -f "$RES/mipmap-$n/ic_launcher.png" ]; then
    "$IM" -size "${s}x${s}" "gradient:#C96442-#783CA0" "$RES/mipmap-$n/ic_launcher.png"
    cp "$RES/mipmap-$n/ic_launcher.png" "$RES/mipmap-$n/ic_launcher_round.png"
  fi
done
[ -f "$RES/drawable-nodpi/banner.png" ] || "$IM" -size 1280x460 "gradient:#1E1E32-#C96442" "$RES/drawable-nodpi/banner.png"
rm -rf "$TMP"
