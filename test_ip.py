import urllib.request
import json
try:
    with urllib.request.urlopen('http://ip-api.com/json') as response:
        data = json.loads(response.read().decode())
        print(data)
except Exception as e:
    print(e)
