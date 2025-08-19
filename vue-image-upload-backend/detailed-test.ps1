$headers = @{"Content-Type" = "application/json"}
$body = '{"username":"testuser","password":"test123"}'

Write-Host "===== 详细测试登录 API ====="
Write-Host "时间: $(Get-Date)"
Write-Host "URL: http://localhost:8080/api/auth/login"
Write-Host "请求方法: POST"
Write-Host "请求头:"
$headers.GetEnumerator() | ForEach-Object { Write-Host "  $($_.Key): $($_.Value)" }
Write-Host "请求体: $body"

Write-Host "\n发送请求..."

$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -Headers $headers -Body $body -UseBasicParsing -Verbose -Debug
    $stopwatch.Stop()
    
    Write-Host "\n响应状态: 成功"
    Write-Host "状态码: $($response.StatusCode)"
    Write-Host "响应时间: $($stopwatch.ElapsedMilliseconds)ms"
    Write-Host "响应头:"
    $response.Headers.GetEnumerator() | ForEach-Object { Write-Host "  $($_.Key): $($_.Value)" }
    Write-Host "响应内容长度: $($response.Content.Length) 字符"
    Write-Host "响应内容: $($response.Content)"
} catch {
    $stopwatch.Stop()
    Write-Host "\n响应状态: 失败"
    Write-Host "响应时间: $($stopwatch.ElapsedMilliseconds)ms"
    Write-Host "错误详情: $_"
    
    if ($_.Exception.Response) {
        $errorResponse = $_.Exception.Response
        Write-Host "错误状态码: $($errorResponse.StatusCode.value__)"
        
        try {
            $errorStream = $errorResponse.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($errorStream)
            $errorContent = $reader.ReadToEnd()
            Write-Host "错误内容长度: $($errorContent.Length) 字符"
            Write-Host "错误内容: $errorContent"
        } catch {
            Write-Host "无法读取错误内容: $_"
        }
    }
}

Write-Host "\n===== 测试完成 ====="