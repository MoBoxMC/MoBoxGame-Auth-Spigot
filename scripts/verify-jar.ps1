$ErrorActionPreference = "Stop"
$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$target = Join-Path $root "target"
$jar = Get-ChildItem -LiteralPath $target -File -Filter "MoBoxGame-Auth-Spigot-*.jar" |
    Where-Object { $_.Name -notlike "original-*" } |
    Select-Object -First 1
if ($null -eq $jar) {
    throw "未找到 Auth-Spigot 插件 JAR"
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
try {
    $forbidden = @(
        "org/moboxmc/MoBoxGame/Lib/",
        "org/bukkit/",
        "org/spigotmc/",
        "org/yaml/snakeyaml/",
        "com/google/gson/",
        "moboxgame/lib/"
    )
    foreach ($prefix in $forbidden) {
        $entry = $archive.Entries | Where-Object { $_.FullName.StartsWith($prefix) } | Select-Object -First 1
        if ($null -ne $entry) {
            throw "Auth-Spigot JAR 包含不应打包的内容：$prefix"
        }
    }

    $required = @(
        "plugin.yml",
        "moboxgame/authspigot/config.yml",
        "moboxgame/authspigot/messages.yml"
    )
    foreach ($name in $required) {
        if ($null -eq $archive.GetEntry($name)) {
            throw "Auth-Spigot JAR 缺少资源：$name"
        }
    }

    $pluginEntry = $archive.GetEntry("plugin.yml")
    $reader = New-Object System.IO.StreamReader($pluginEntry.Open())
    try {
        $pluginYaml = $reader.ReadToEnd()
    } finally {
        $reader.Dispose()
    }
    if ($pluginYaml -notmatch "(?m)^depend:\s*\[[^\]]*MoBoxGame-Lib") {
        throw "plugin.yml 未声明 MoBoxGame-Lib 依赖"
    }
    if ($pluginYaml -notmatch "(?m)^  authspigot:") {
        throw "plugin.yml 未声明 authspigot 命令"
    }
} finally {
    $archive.Dispose()
}

$javaClass = "org.moboxmc.MoBoxGame.AuthSpigot.MoBoxGameAuthSpigot"
$javapOutput = & javap -verbose -classpath $jar.FullName $javaClass 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "无法读取主类字节码版本：$javapOutput"
}
if (($javapOutput -join "`n") -notmatch "major version:\s*52") {
    throw "主类不是 Java 8 字节码（major version 52）"
}

Write-Output "JAR 内容检查通过：无 Lib/Spigot API/Gson/SnakeYAML，主类为 Java 8 字节码"
