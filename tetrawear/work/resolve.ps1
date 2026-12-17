$ids = @("f_91074_","m_22120_","f_104207_","f_91073_","m_171324_","m_171599_","f_256913_","f_22281_","f_82481_","f_82479_","f_118083_","f_252432_")
$tsrg = Get-Content "D:\mod移植\2026-11-13\reference\work\addons\joined1201b.tsrg"
$cur = $null
foreach ($line in $tsrg) {
  if (-not $line.StartsWith("`t")) { $cur = ($line -split ' ')[0]; continue }
  foreach ($id in $ids) {
    if ($line -match "\s$([regex]::Escape($id))\s") {
      "{0} | class={1} | {2}" -f $id, $cur, $line.Trim()
    }
  }
}
