import re

with open('app/src/main/res/layout/custom_player_view.xml', 'r') as f:
    content = f.read()

content = content.replace('app:surface_type="texture_view"', 'app:surface_type="surface_view"')

with open('app/src/main/res/layout/custom_player_view.xml', 'w') as f:
    f.write(content)
