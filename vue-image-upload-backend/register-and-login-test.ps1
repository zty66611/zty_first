# 注册并登录测试脚本 - 修复版本
# 首先尝试注册用户
Write-Host "Trying to register test user..."
$registerResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/register" -Method POST -ContentType "application/json" -Body '{"username":"testuser","email":"testuser@example.com","password":"test123"}' -ErrorAction SilentlyContinue

if ($registerResponse) {
    Write-Host "Register response status code: $($registerResponse.StatusCode)"
    Write-Host "Register response content: $($registerResponse.Content)"
} else {
    Write-Host "Register failed: $($Error[0].Exception.Message)"
    if ($Error[0].Exception.Response) {
        $response = $Error[0].Exception.Response
        $statusCode = $response.StatusCode
        $streamReader = New-Object System.IO.StreamReader($response.GetResponseStream())
        $responseBody = $streamReader.ReadToEnd()
        $streamReader.Close()
        Write-Host "Register failed status code: $statusCode"
        Write-Host "Register failed response content: $responseBody"
    }
    # Clear errors so next request isn't affected
    $Error.Clear()
}

# Wait for 1 second
sleep 1

# Then try to login
Write-Host "\nTrying to login test user..."
$loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body '{"username":"testuser","password":"test123"}' -ErrorAction SilentlyContinue

if ($loginResponse) {
    Write-Host "Login response status code: $($loginResponse.StatusCode)"
    Write-Host "Login response content: $($loginResponse.Content)"
} else {
    Write-Host "Login failed: $($Error[0].Exception.Message)"
    if ($Error[0].Exception.Response) {
        $response = $Error[0].Exception.Response
        $statusCode = $response.StatusCode
        $streamReader = New-Object System.IO.StreamReader($response.GetResponseStream())
        $responseBody = $streamReader.ReadToEnd()
        $streamReader.Close()
        Write-Host "Login failed status code: $statusCode"
        Write-Host "Login failed response content: $responseBody"
    }
}