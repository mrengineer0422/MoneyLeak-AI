<#
.SYNOPSIS
  Parse a uiautomator window dump (produced by driver.sh dump) and print every
  clickable element's exact on-device pixel bounds and text.

.DESCRIPTION
  Screenshots get displayed to agents at a downscaled size with a "multiply
  coordinates by N" note. Eyeballing that math on a phone-sized screenshot is
  how you tap the wrong element (confirmed repeatedly in this project's QA
  pass - see SKILL.md Gotchas). This script gives you the real bounds instead,
  in the same coordinate space driver.sh tap/key expect.

.EXAMPLE
  powershell -File dump-bounds.ps1 -Path .\shots\settings.xml
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Path
)

[xml]$xml = Get-Content $Path -Raw
$nodes = $xml.SelectNodes("//node[@clickable='true']")
foreach ($n in $nodes) {
    $b = $n.bounds
    if ($b -match '\[(\d+),(\d+)\]\[(\d+),(\d+)\]') {
        $cx = [math]::Round(([int]$matches[1] + [int]$matches[3]) / 2)
        $cy = [math]::Round(([int]$matches[2] + [int]$matches[4]) / 2)
        Write-Output ("{0,-24} center=({1},{2})  text='{3}'" -f $b, $cx, $cy, $n.text)
    }
}

Write-Output ""
Write-Output "All text on screen (for locating labels near an unlabeled control):"
$texts = $xml.SelectNodes("//node[@text!='']")
foreach ($n in $texts) {
    Write-Output ("{0,-24} '{1}'" -f $n.bounds, $n.text)
}
