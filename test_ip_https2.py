import urllib.request
import json
try:
    req = urllib.request.Request('https://freeipapi.com/api/json/', headers={'User-Agent': 'Mozilla/5.0'})
    with urllib.request.urlopen(req) as response:
        data = json.loads(response.read().decode())
        print(data)
except Exception as e:
    print(e)
