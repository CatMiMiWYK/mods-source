$root = "D:\mod移植\2026-11-13\addons\tetrawear\src\main\java\se\mickelus\tetrawear"
$map = [ordered]@{
  "net.minecraftforge.eventbus.api.SubscribeEvent" = "net.neoforged.bus.api.SubscribeEvent"
  "net.minecraftforge.eventbus.api.EventPriority" = "net.neoforged.bus.api.EventPriority"
  "net.minecraftforge.eventbus.api.IEventBus" = "net.neoforged.bus.api.IEventBus"
  "net.minecraftforge.client.event." = "net.neoforged.neoforge.client.event."
  "net.minecraftforge.event." = "net.neoforged.neoforge.event."
  "net.minecraftforge.registries.RegistryObject" = "net.neoforged.neoforge.registries.DeferredHolder"
  "net.minecraftforge.common.ForgeConfigSpec" = "net.neoforged.neoforge.common.ModConfigSpec"
  "net.minecraftforge.common.MinecraftForge" = "net.neoforged.neoforge.common.NeoForge"
  "net.minecraftforge.api.distmarker" = "net.neoforged.api.distmarker"
  "net.minecraftforge.fml.event." = "net.neoforged.fml.event."
  "net.minecraftforge.fml.loading." = "net.neoforged.fml.loading."
  "net.minecraftforge.client.extensions.common." = "net.neoforged.neoforge.client.extensions.common."
  "MinecraftForge.EVENT_BUS" = "NeoForge.EVENT_BUS"
  "ForgeConfigSpec" = "ModConfigSpec"
}
$files = Get-ChildItem $root -Recurse -Filter *.java
$n = 0
foreach ($f in $files) {
  $t = [System.IO.File]::ReadAllText($f.FullName)
  $orig = $t
  foreach ($k in $map.Keys) { $t = $t.Replace($k, $map[$k]) }
  if ($t -ne $orig) { [System.IO.File]::WriteAllText($f.FullName, $t); $n++ }
}
"changed: $n"
