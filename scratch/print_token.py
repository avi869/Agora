with open('c:/Agora/app/src/main/java/com/example/agora/constants/AppConstants.kt', 'r') as f:
    content = f.read()

import re
m = re.search(r'val AGORA_TOKEN = "([^"]+)"', content)
if m:
    token = m.group(1)
    print('Token:', token)
    print('Token Length:', len(token))
    base64_part = token[3:]
    print('Base64 Part:', base64_part)
    print('Base64 Length:', len(base64_part))
else:
    print('Token not found')
