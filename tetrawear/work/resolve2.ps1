$f="D:\mod移植\2026-11-13\reference\work\addons\client1201.txt"
$cur=$null
$want=@{"enn"=@("s","t");"bhg"=@("f");"eei"=@("c","e");"fee"=@("k");"fum"=@("d");"jc"=@("D");"aoi"=@("d")}
foreach($line in Get-Content $f){
  if($line -match "^(\S+) -> (\S+):$"){ $cur=$Matches[2]; continue }
  if($cur -and $want.ContainsKey($cur)){
    foreach($o in $want[$cur]){
      if($line -match "^\s+\d+:\d+:(\S+) ([^ (]+) -> $([regex]::Escape($o))$"){ "$cur | $($Matches[1]) $($Matches[2]) -> $o" }
    }
  }
}
