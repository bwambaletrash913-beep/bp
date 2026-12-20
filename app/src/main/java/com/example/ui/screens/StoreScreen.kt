package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ProductEntity
import com.example.ui.components.BpCard
import com.example.ui.components.BpEmptyState
import com.example.ui.components.BpPill
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.components.BpTextField

@Composable
fun StoreScreen(
    products: List<ProductEntity>,
    onAddProduct: (name: String, price: String, description: String) -> Unit,
    onDeleteProduct: (Int) -> Unit,
    onShareProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BpSectionTitle(title = stringResource(R.string.store_title))
            }

            item {
                BpCard {
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text(
                            text = "Add a product or service",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BpTextField(
                            label = "Item / product name *",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Product name",
                            testTag = "store_name_input"
                        )
                        BpTextField(
                            label = "Price and currency *",
                            value = price,
                            onValueChange = { price = it },
                            placeholder = "e.g. UGX 25,000",
                            testTag = "store_price_input"
                        )
                        BpTextField(
                            label = "Item description",
                            value = description,
                            onValueChange = { description = it },
                            placeholder = "Describe the item",
                            singleLine = false,
                            minLines = 2,
                            testTag = "store_desc_input"
                        )
                        BpPrimaryButton(
                            text = stringResource(R.string.store_add),
                            icon = Icons.Outlined.Add,
                            onClick = {
                                onAddProduct(name, price, description)
                                if (name.isNotBlank() && price.isNotBlank()) {
                                    name = ""
                                    price = ""
                                    description = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "store_add_button"
                        )
                    }
                }
            }

            item {
                BpSectionTitle(title = "Listed items (${products.size})")
            }

            if (products.isEmpty()) {
                item {
                    BpCard {
                        BpEmptyState(
                            title = stringResource(R.string.store_empty_title),
                            subtitle = stringResource(R.string.store_empty_sub),
                            imageRes = R.drawable.img_empty_store
                        )
                    }
                }
            } else {
                items(products, key = { it.id }) { product ->
                    BpCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                BpPill(
                                    text = product.price
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onShareProduct(product) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Share product",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(onClick = { onDeleteProduct(product.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Remove product",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        if (product.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = product.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
