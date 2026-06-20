import sys
import os

# Fix relative import in AccessToken2.py so we can import it directly
with open("c:/Agora/scratch/AccessToken2.py", "r") as f:
    code = f.read()

code = code.replace("from .Packer import *", "from Packer import *")

with open("c:/Agora/scratch/AccessToken2.py", "w") as f:
    f.write(code)

sys.path.append("c:/Agora/scratch")
from AccessToken2 import AccessToken

token = "007eJxTYFgRcmzbnoPP/IJ4ZgrvOxylpLhxxeNlS8JOblhV5sNsoJChwGBonJhoamRibpKcZGRiaGxqYWxpCBQzMTM2MDQ1N09VrtfNyghkZJCvZ2NghEIQn4WhKD8/l4EBABAkHOQ="

t = AccessToken()
try:
    res = t.from_string(token)
    print("Parsing success:", res)
    # Read name-mangled private attributes
    app_id = getattr(t, "_AccessToken__app_id").decode('utf-8')
    issue_ts = getattr(t, "_AccessToken__issue_ts")
    expire = getattr(t, "_AccessToken__expire")
    salt = getattr(t, "_AccessToken__salt")
    services = getattr(t, "_AccessToken__service")
    
    print(f"App ID in token: {app_id}")
    print(f"Issue timestamp: {issue_ts}")
    print(f"Expire (seconds): {expire}")
    print(f"Salt: {salt}")
    
    for s_type, s in services.items():
        print(f"Service Type: {s_type}")
        if s_type == 1: # RTC Service
            channel_name = getattr(s, "_ServiceRtc__channel_name").decode('utf-8')
            uid = getattr(s, "_ServiceRtc__uid").decode('utf-8')
            print(f"  Channel Name: {channel_name}")
            print(f"  UID: {uid if uid else '0 (any uid)'}")
            
except Exception as e:
    import traceback
    traceback.print_exc()
