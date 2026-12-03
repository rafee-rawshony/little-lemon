package com.example.litlelemon

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.litlelemon.ui.theme.Karla
import com.example.litlelemon.ui.theme.LitleLemonTheme
import com.example.litlelemon.ui.theme.MarkaziText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(navController: NavHostController, database: AppDatabase) {
    // collect real time data from database
    val menuItems by database.menuItemDao().getAllMenuItems().observeAsState(emptyList())

    // States for Search and Category filter
    var searchPhrase by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // 1. Header (Logo and Profile Icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Little Lemon Logo",
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(40.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            // Profile Icon Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFEDEFEE))
                    .clickable { navController.navigate(Profile.route) },
                contentAlignment = Alignment.Center
            ) {
                // Profile Placeholder image or emoji
                Text(text = "👤", fontSize = 24.sp)
            }
        }

        // 2. Hero Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF495E57))
                .padding(16.dp)
        ) {
            Text(
                text = "Little Lemon",
                fontSize = 40.sp,
                fontFamily = MarkaziText,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF4CE14)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.6f)) {
                    Text(
                        text = "Chicago",
                        fontSize = 24.sp,
                        fontFamily = MarkaziText,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We are a family owned Mediterranean restaurant, focused on traditional recipes served with a modern twist.",
                        fontSize = 16.sp,
                        fontFamily = Karla,
                        color = Color.White
                    )
                }
                // Hero Image Placeholder (uses logo since hero image is not available yet)
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Hero Image",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White),
                    contentScale = ContentScale.Inside
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Search Bar
            OutlinedTextField(
                value = searchPhrase,
                onValueChange = { searchPhrase = it },
                placeholder = { Text("Enter search phrase", fontFamily = Karla) },
                modifier = Modifier
                    .fillMaxWidth(),
                leadingIcon = { 
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_search),
                        contentDescription = "Search Icon"
                    )
                },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFEDEFEE),
                    focusedContainerColor = Color(0xFFEDEFEE),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent
                )
            )
        }
        
        // 3. Category Buttons
        Text(
            text = "ORDER FOR DELIVERY!",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CategoryButton(title = "starters", selectedCategory = selectedCategory) { selectedCategory = it }
            CategoryButton(title = "mains", selectedCategory = selectedCategory) { selectedCategory = it }
            CategoryButton(title = "desserts", selectedCategory = selectedCategory) { selectedCategory = it }
            CategoryButton(title = "drinks", selectedCategory = selectedCategory) { selectedCategory = it }
        }
        
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color.LightGray)

        // Filter Logic:
        var filteredMenuItems = menuItems

        // Filter by Search Phrase
        if (searchPhrase.isNotBlank()) {
            filteredMenuItems = filteredMenuItems.filter { 
                it.title.contains(searchPhrase, ignoreCase = true) 
            }
        }

        // Filter by Category
        if (selectedCategory.isNotBlank()) {
            filteredMenuItems = filteredMenuItems.filter { 
                it.category.equals(selectedCategory, ignoreCase = true) 
            }
        }

        // 4. Menu Items List
        MenuItems(filteredMenuItems)
    }
}

@Composable
fun CategoryButton(title: String, selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val isSelected = title == selectedCategory
    Button(
        onClick = {
            // Toggle selection
            if (isSelected) onCategorySelected("") else onCategorySelected(title)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFFF4CE14) else Color(0xFFEDEFEE)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = title.replaceFirstChar { it.uppercase() },
            color = if (isSelected) Color.White else Color(0xFF333333),
            fontWeight = FontWeight.Bold,
            fontFamily = Karla
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MenuItems(items: List<MenuItemRoom>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        items(items) { menuItem ->
            MenuItem(menuItem)
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun MenuItem(item: MenuItemRoom) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = item.title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth(0.7f)) {
                Text(
                    text = item.description,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontFamily = Karla,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$${item.price}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            GlideImage(
                model = item.image,
                contentDescription = item.title,
                modifier = Modifier
                    .size(80.dp),
                contentScale = ContentScale.Crop
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = 16.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomePreview() {
    LitleLemonTheme {
        // We skip previewing Home directly because passing a Room Database to a Preview is complex.
    }
}
