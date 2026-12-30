#!/usr/bin/env bash
# Sprawdza, czy gałąź modułu zmienia tylko pliki tego modułu.
# Użycie na swojej gałęzi: scripts/sprawdz-zakres.sh
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

branch="${GALAZ:-$(git branch --show-current)}"
case "$branch" in
  modul/m1-loty) module=flights; number=1; doc=m1-loty ;;
  modul/m2-rezerwacje) module=reservations; number=2; doc=m2-rezerwacje ;;
  modul/m3-odprawa) module=checkin; number=3; doc=m3-odprawa ;;
  modul/m4-bagaz) module=baggage; number=4; doc=m4-bagaz ;;
  modul/m5-personel) module=staff; number=5; doc=m5-personel ;;
  modul/m6-bezpieczenstwo) module=security; number=6; doc=m6-bezpieczenstwo ;;
  modul/core) module=core; number=7; doc=core ;;
  modul/panel-dyrektora) module=dashboard; number=8; doc=panel-dyrektora ;;
  modul/*) echo "Nieznana gałąź modułu: $branch. Nazwy są w docs/ZASADY-WSPOLPRACY.md."; exit 1 ;;
  *) echo "Gałąź $branch nie należy do modułu, pomijam kontrolę zakresu."; exit 0 ;;
esac

res=backend/src/main/resources/db
allowed="^(backend/src/(main|test)/java/pl/zsol/$module/|backend/src/test/resources/$module/|$res/migration/$module/|$res/demo/V20[0-9]{10}_${number}__[a-z0-9_]+\.sql$|frontend/src/modules/$module/|docs/moduly/$doc(\.md$|/))"

# Zmiany zatwierdzone, niezatwierdzone i nowe pliki
base="$(git merge-base origin/main HEAD)"
files="$( { git -c core.quotePath=false diff --name-only --no-renames "$base"
            git -c core.quotePath=false ls-files --others --exclude-standard; } | sort -u)"
outside="$(grep -vE "$allowed" <<<"$files" | sed '/^$/d' || true)"

if [[ -n "$outside" ]]; then
  echo "Te pliki nie należą do modułu $module:"
  sed 's/^/  /' <<<"$outside"
  echo "Cofnij te zmiany albo uzgodnij je z kierownikiem w osobnym zgłoszeniu."
  exit 1
fi
if grep -q "/pl/zsol/$module/api/" <<<"$files"; then
  echo "Uwaga: zmieniasz kontrakt modułu $module. Uzgodnij to z osobami, które go używają."
fi
echo "Zakres modułu $module jest poprawny."
