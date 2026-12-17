$src = "D:\mod移植\2026-11-13\addons\tetrawear\work\decompiled-mapped\se"
$dst = "D:\mod移植\2026-11-13\addons\tetrawear\src\main\java\se"
$files = Get-ChildItem $src -Recurse -Filter *.java
foreach ($f in $files) {
  $rel = $f.FullName.Substring($src.Length + 1)
  $target = Join-Path $dst $rel
  $dir = Split-Path $target -Parent
  if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  [System.IO.File]::WriteAllText($target, [System.IO.File]::ReadAllText($f.FullName))
}
"copied: $($files.Count)"
