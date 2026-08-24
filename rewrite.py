import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

# Replace Box(modifier = modifier.fillMaxSize()) { with Column(modifier = modifier.fillMaxSize()) { Box(modifier = Modifier.weight(1f)) {
content = content.replace("Box(modifier = modifier.fillMaxSize()) {\n        Scaffold(", "Column(modifier = modifier.fillMaxSize()) {\n    Box(modifier = Modifier.weight(1f)) {\n        Scaffold(")

# Remove AdBanner from bottomBar
old_bottom_bar = """        bottomBar = {
            Column {
                Box(modifier = Modifier.fillMaxWidth().background(SurfaceLight)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Reklamları Kaldır",
                            fontSize = 11.sp,
                            color = AppleEmeraldDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.openAuthDialog("Reklamları kaldırma özelliği yakında eklenecektir.")
                                }
                        )
                        AdBanner()
                    }
                }
            NavigationBar("""

new_bottom_bar = """        bottomBar = {
            Column {
            NavigationBar("""
content = content.replace(old_bottom_bar, new_bottom_bar)

# Find the end of MainScreen function and add the AdBanner block
end_index = content.rfind("}")

ad_banner_block = """
    Box(modifier = Modifier.fillMaxWidth().background(SurfaceLight).navigationBarsPadding()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Reklamları Kaldır",
                fontSize = 11.sp,
                color = AppleEmeraldDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .clickable {
                        viewModel.openAuthDialog("Reklamları kaldırma özelliği yakında eklenecektir.")
                    }
            )
            com.example.ui.components.AdBanner()
        }
    }
}"""

content = content[:end_index] + "    }" + ad_banner_block

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.write(content)

