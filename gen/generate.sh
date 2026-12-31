#!/usr/bin/env bash
# Sable source generator. Manifest-driven and idempotent.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MANIFEST="$ROOT/manifest/modules.json"
OUT="$ROOT/build/generated/sable"
HEADER='// GENERATED — edit manifest/modules.json or gen/generate.sh. Do not edit by hand.'
command -v jq >/dev/null || { echo "generate.sh: jq is required" >&2; exit 1; }
[[ -f "$MANIFEST" ]] || { echo "generate.sh: manifest not found at $MANIFEST" >&2; exit 1; }
mkdir -p "$OUT/modules/combat" "$OUT/registry" "$OUT/module"
write_if_changed() {
  local path="$1" tmp
  tmp="$(mktemp)"
  cat > "$tmp"
  if [[ -f "$path" ]] && cmp -s "$tmp" "$path"; then rm -f "$tmp"; else mv "$tmp" "$path"; fi
}
sanitize() { echo "$1" | tr -cd 'A-Za-z0-9'; }
cat_count=$(jq '.modules | length' "$MANIFEST")
echo "generate.sh: $cat_count modules in manifest"
while IFS= read -r module; do
  name="$(echo "$module" | jq -r '.name')"
  slug="$(sanitize "$name")"
  desc="$(echo "$module" | jq -r '.description')"
  key="$(echo "$module" | jq -r '.key')"
  enabled_default="$(echo "$module" | jq -r '.enabledByDefault // false')"
  {
    echo "$HEADER"
    echo "package com.enik.sable.modules.combat;"
    echo
    echo "import com.enik.sable.module.Category;"
    echo "import com.enik.sable.module.Module;"
    echo "import com.enik.sable.module.setting.*;"
    echo "import org.lwjgl.glfw.GLFW;"
    echo
    echo "/**"
    echo " * $desc"
    echo " */"
    echo "public class ${slug}Module extends Module {"
    echo "    public ${slug}Module() {"
    echo "        super(\"${name}\", \"${desc}\", Category.COMBAT, GLFW.GLFW_KEY_${key});"
    echo "        setEnabledByDefault(${enabled_default});"
    setting_count=$(echo "$module" | jq '.settings | length')
    for ((s=0; s<setting_count; s++)); do
      setting="$(echo "$module" | jq ".settings[$s]")"
      stype="$(echo "$setting" | jq -r '.type')"
      sname="$(echo "$setting" | jq -r '.name')"
      case "$stype" in
        number)
          min="$(echo "$setting" | jq -r '.min')"; max="$(echo "$setting" | jq -r '.max')"; default="$(echo "$setting" | jq -r '.default')"
          echo "        add(new NumberSetting(\"${sname}\", ${min}, ${max}, ${default}));" ;;
        boolean)
          default="$(echo "$setting" | jq -r '.default')"
          echo "        add(new BooleanSetting(\"${sname}\", ${default}));" ;;
        mode)
          modes="$(echo "$setting" | jq -r '.options | map("\"" + . + "\"") | join(", ")')"; default="$(echo "$setting" | jq -r '.default')"
          echo "        add(new ModeSetting(\"${sname}\", \"${default}\", new String[]{${modes}}));" ;;
        *) echo "unknown setting type: $stype" >&2; exit 1 ;;
      esac
    done
    echo "    }"
    echo "    @Override protected void onEnable() {}"
    echo "    @Override protected void onDisable() {}"
    echo "    @Override public void onTick() {}"
    echo "}"
  } | write_if_changed "$OUT/modules/combat/${slug}Module.java"
done < <(jq -c '.modules[]' "$MANIFEST")
{
  echo "$HEADER"
  echo "package com.enik.sable.registry;"
  echo "import com.enik.sable.module.ModuleRegistry;"
  echo "import com.enik.sable.modules.combat.*;"
  echo "public final class GeneratedRegistry {"
  echo "  private GeneratedRegistry() {}"
  echo "  public static void registerAll(ModuleRegistry registry) {"
  while IFS= read -r name; do slug="$(sanitize "$name")"; echo "    registry.register(new ${slug}Module());"; done < <(jq -r '.modules[].name' "$MANIFEST")
  echo "  }"
  echo "}"
} | write_if_changed "$OUT/registry/GeneratedRegistry.java"
{
  echo "$HEADER"
  echo "package com.enik.sable.module;"
  echo "import com.enik.sable.gui.Icons;"
  echo "public enum Category {"
  while IFS= read -r c; do
    cname="$(echo "$c" | jq -r '.id' | tr '[:lower:]' '[:upper:]')"
    cname_rest="$(echo "$cname" | cut -c1)$(echo "$cname" | cut -c2- | tr '[:upper:]' '[:lower:]')"
    cdisplay="$(echo "$c" | jq -r '.label')"; cicon="$(echo "$c" | jq -r '.icon')"
    echo "  ${cname_rest}(\"${cdisplay}\", \"${cicon}\"),"
  done < <(jq -c '.categories[]' "$MANIFEST")
  echo "  ;"
  echo "  private final String label; private final String iconKey;"
  echo "  Category(String label, String iconKey) { this.label=label; this.iconKey=iconKey; }"
  echo "  public String getLabel() { return label; }"
  echo "  public String getIconKey() { return iconKey; }"
  echo "}"
} | write_if_changed "$OUT/module/Category.java"
echo "generate.sh: wrote $(find "$OUT" -name '*.java' | wc -l | tr -d ' ') java files"
