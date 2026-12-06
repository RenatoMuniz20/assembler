# Monta os programas do Project 06 (pasta tests\) e compara cada .hack gerado
# com o .hack de referência (*_referencia.hack), linha a linha e na ordem.
#
# Uso (na raiz do repositório):
#   powershell -ExecutionPolicy Bypass -File comparar.ps1
#   powershell -ExecutionPolicy Bypass -File comparar.ps1 -Etapa 1   # só as versões sem símbolos

param([int]$Etapa = 2)

$programas = @("add\Add", "max\MaxL", "rect\RectL", "pong\PongL")
if ($Etapa -ge 2) {
    $programas += @("max\Max", "rect\Rect", "pong\Pong")
}

$falhas = 0
foreach ($p in $programas) {
    $asm = "tests\$p.asm"
    $gerado = "tests\$p.hack"
    $referencia = "tests\${p}_referencia.hack"

    if (-not (Test-Path $asm) -or -not (Test-Path $referencia)) {
        Write-Host "FALTANDO   $p (precisa de $asm e $referencia)" -ForegroundColor Yellow
        $falhas++
        continue
    }

    & "$PSScriptRoot\assembler.bat" $asm | Out-Null
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERRO       $p (o montador falhou)" -ForegroundColor Red
        $falhas++
        continue
    }

    $a = Get-Content $gerado
    $b = Get-Content $referencia
    if (($a -join "`n") -eq ($b -join "`n")) {
        Write-Host ("IDENTICO   {0,-12} {1,6} instrucoes" -f $p, $a.Count) -ForegroundColor Green
    } else {
        $n = [Math]::Min($a.Count, $b.Count)
        $linha = 0
        while ($linha -lt $n -and $a[$linha] -eq $b[$linha]) { $linha++ }
        Write-Host ("DIFERENTE  {0,-12} primeira diferenca na linha {1}" -f $p, ($linha + 1)) -ForegroundColor Red
        $falhas++
    }
}

if ($falhas -eq 0) {
    Write-Host "`nTodos os programas sao identicos a referencia." -ForegroundColor Green
} else {
    Write-Host "`n$falhas programa(s) com problema." -ForegroundColor Red
    exit 1
}
