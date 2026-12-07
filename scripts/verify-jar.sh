#!/usr/bin/env bash
set -euo pipefail

jar_file="$(find target -maxdepth 1 -type f -name 'MoBoxGame-Auth-Spigot-*.jar' ! -name 'original-*' | head -n 1)"
if [[ -z "${jar_file}" ]]; then
  echo "未找到 Auth-Spigot 插件 JAR"
  exit 1
fi

echo "检查 JAR：${jar_file}"
entries="$(unzip -Z1 "${jar_file}")"
for prefix in \
  'org/moboxmc/MoBoxGame/Lib/' \
  'org/bukkit/' \
  'org/spigotmc/' \
  'org/yaml/snakeyaml/' \
  'com/google/gson/' \
  'moboxgame/lib/'
do
  if grep -q "^${prefix}" <<< "${entries}"; then
    echo "错误：Auth-Spigot JAR 包含不应打包的内容：${prefix}"
    exit 1
  fi
done

for name in plugin.yml moboxgame/authspigot/config.yml moboxgame/authspigot/messages.yml
do
  if ! grep -qx "${name}" <<< "${entries}"; then
    echo "错误：Auth-Spigot JAR 缺少资源：${name}"
    exit 1
  fi
done

if ! unzip -p "${jar_file}" plugin.yml | grep -Eq '^depend:[[:space:]]*\[[^]]*MoBoxGame-Lib'; then
  echo "错误：plugin.yml 未声明 MoBoxGame-Lib 依赖"
  exit 1
fi
if ! unzip -p "${jar_file}" plugin.yml | grep -Eq '^  authspigot:'; then
  echo "错误：plugin.yml 未声明 authspigot 命令"
  exit 1
fi

javap_output="$(javap -verbose -classpath "${jar_file}" org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot)"
if ! grep -Eq 'major version:[[:space:]]*52' <<< "${javap_output}"; then
  echo "错误：主类不是 Java 8 字节码（major version 52）"
  exit 1
fi

echo "JAR 内容检查通过：无 Lib/Spigot API/Gson/SnakeYAML，主类为 Java 8 字节码"
