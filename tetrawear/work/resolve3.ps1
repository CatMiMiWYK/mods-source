$ids = @("m_216455_","m_262792_","m_41737_","m_41638_","m_143795_","m_13776_","m_13906_","m_37643_","m_128376_","m_41622_","m_128365_","m_255058_","m_61124_","m_6443_","m_233562_","m_22111_")
$tsrg = Get-Content "D:\mod移植\2026-11-13\reference\work\addons\joined1201b.tsrg"
$cur = $null
foreach ($line in $tsrg) {
  if (-not $line.StartsWith("`t")) { $cur = ($line -split ' ')[0]; continue }
  foreach ($id in $ids) {
    if ($line -match "\s$([regex]::Escape($id))\s") { "{0} | class={1} | {2}" -f $id, $cur, $line.Trim() }
  }
}
