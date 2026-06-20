import base64
import zlib

token_b64 = 'eJxTYFgRcmzbnoPP/IJ4ZgrvOxylpLhxxeNlS8JOblhV5sNsoJChwGBonJhoamRibpKcZGRiaGxqYWxpCBQzMTM2MDQ1N09VrtfNaghkZJCvZ2NghEIQn4WhKD8/l4EBABAkHOQ='
b = base64.b64decode(token_b64)

print("Total base64 decoded bytes:", len(b))

# Try standard decompression
try:
    dec = zlib.decompress(b)
    print("Standard decompression successful, length:", len(dec))
except Exception as e:
    print("Standard decompression failed:", repr(e))

# Try using decompressobj to see how much we can decompress
try:
    dobj = zlib.decompressobj()
    dec = dobj.decompress(b)
    print("Decompressed bytes so far:", len(dec))
    print("Unused input length:", len(dobj.unused_data))
    print("Extracted hex:", dec.hex())
except Exception as e:
    print("Decompressobj failed:", repr(e))
