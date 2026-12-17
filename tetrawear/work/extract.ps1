Add-Type -AssemblyName System.IO.Compression.FileSystem
$src = "D:\PCL 正式版 2.13.0.1\.minecraft\versions\Create-Delight-Remake\mods\tetrawear-1.20.1-1.0.0.jar"
$dst = "D:\mod移植\2026-11-13\addons\tetrawear\src\main\resources"
$z = [System.IO.Compression.ZipFile]::OpenRead($src)
$count = 0
foreach ($e in $z.Entries) {
  $n = $e.FullName
  if ($e.Length -eq 0 -and $n.EndsWith("/")) { continue }
  if (-not ($n.StartsWith("assets/") -or $n.StartsWith("data/"))) { continue }
  $rel = $n -replace "^data/tetrawear/loot_tables/", "data/tetrawear/loot_table/"
  $rel = $rel -replace "^data/tetrawear/tags/blocks/", "data/tetrawear/tags/block/"
  $rel = $rel -replace "^data/tetrawear/tags/items/", "data/tetrawear/tags/item/"
  $rel = $rel -replace "^data/tetra/tags/blocks/", "data/tetra/tags/block/"
  $target = Join-Path $dst ($rel -replace "/", "\")
  $dir = Split-Path $target -Parent
  if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  [System.IO.Compression.ZipFileExtensions]::ExtractToFile($e, $target, $true)
  $count++
}
$z.Dispose()
"extracted: $count"
