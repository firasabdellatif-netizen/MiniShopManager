package com.example.minishopmanager

import android.content.ContentValues
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

data class Product(val name: String, val price: Int, val icon: Int)

class ProductAdapter(
    context: Context,
    private val products: List<Product>,
    private val onBuy: (Product) -> Unit
) : ArrayAdapter<Product>(context, 0, products) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
        val product = products[position]

        view.findViewById<ImageView>(R.id.ivProduct).setImageResource(product.icon)
        view.findViewById<TextView>(R.id.tvProductName).text = "${product.name} - ${product.price} DT"
        view.findViewById<Button>(R.id.btnBuy).setOnClickListener { onBuy(product) }
        return view
    }
}

class CatalogActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)

        dbHelper = DBHelper(this)
        val listView = findViewById<ListView>(R.id.listViewProducts)
        val products = lireProduitsDepuisJSON()

        listView.adapter = ProductAdapter(this, products) { ajouterAuPanier(it) }

        listView.setOnItemClickListener { _, _, position, _ ->
            ajouterAuPanier(products[position])
        }
    }

    private fun ajouterAuPanier(product: Product) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("nom", product.name)
            put("prix", product.price)
        }
        db.insert("panier", null, values)
        db.close()
        Toast.makeText(this, "${product.name} ajouté au panier", Toast.LENGTH_SHORT).show()
    }

    private fun lireProduitsDepuisJSON(): List<Product> {
        val liste = ArrayList<Product>()
        val jsonString = assets.open("produits.json").bufferedReader().use { it.readText() }
        val array = JSONObject(jsonString).getJSONArray("produits")
        for (i in 0 until array.length()) {
            val p = array.getJSONObject(i)
            val nom = p.getString("nom")
            liste.add(Product(nom, p.getInt("prix"), iconPour(nom)))
        }
        return liste
    }

    private fun iconPour(nom: String): Int = when (nom) {
        "Téléphone" -> android.R.drawable.ic_menu_call
        "Casque Bluetooth" -> android.R.drawable.ic_lock_silent_mode_off
        "Montre connectée" -> android.R.drawable.ic_menu_compass
        "Chargeur USB" -> android.R.drawable.ic_lock_idle_charging
        "Accessoires" -> android.R.drawable.ic_menu_gallery
        "Cosmétiques" -> android.R.drawable.ic_menu_edit
        else -> android.R.drawable.ic_menu_gallery
    }
}