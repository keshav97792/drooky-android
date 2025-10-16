package com.live.drooky.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.live.drooky.databinding.ItemSingleMultiBinding
import com.live.drooky.model.SingleMultiModel

class SingleMultiAdapter(
    private val context: Context,
    private var list: ArrayList<SingleMultiModel>
) : RecyclerView.Adapter<SingleMultiAdapter.MyViewHolder>() {

    // static list of print types
    private val printTypes = listOf("Select","FDM", "SLA", "SLS")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemSingleMultiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val model = list[position]
        val binding = holder.binding

        // ------------------ Print Type ------------------
        val typeAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, printTypes)
        binding.spinnerPrintType.adapter = typeAdapter

        // restore selected type
        model.printType?.let { saved ->
            val idx = printTypes.indexOf(saved)
            if (idx >= 0) binding.spinnerPrintType.setSelection(idx)
        }

        binding.spinnerPrintType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                val selectedType = printTypes[pos]
                model.printType = selectedType

                // filter distinct materials by type
                Log.d("safsgdgasg",Gson().toJson(list))
                Log.d("safsgdgasg",selectedType)
                val materials = model.list.filter { it.printer_type.equals(selectedType, true) }
                    .map { it.material_type }
                    .distinct().toCollection(ArrayList())
                Log.d("safsgdgasgsfdssg",Gson().toJson(materials))
                materials.add(0,"Select")

                val matAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, materials)
                binding.spinnerPrintMaterial.adapter = matAdapter

                // restore saved material
                model.printMaterial?.let { saved ->
                    val idx = materials.indexOf(saved)
                    if (idx >= 0) binding.spinnerPrintMaterial.setSelection(idx)
                } ?: run { model.printMaterial = null }

                // clear color
                model.color = null
                binding.spinnerMaterialColor.adapter = null
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // ------------------ Print Material ------------------
        binding.spinnerPrintMaterial.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                val selectedMaterial = parent.getItemAtPosition(pos)?.toString() ?: return
                model.printMaterial = selectedMaterial

                // filter distinct colors by type + material
                val colors = model.list.filter {
                    it.printer_type.equals(model.printType, true) &&
                            it.material_type.equals(selectedMaterial, true)
                }.map { it.color }.distinct().toCollection(ArrayList())
                colors.add(0,"Select")

                val colorAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, colors)
                binding.spinnerMaterialColor.adapter = colorAdapter

                // restore saved color
                model.color?.let { saved ->
                    val idx = colors.indexOf(saved)
                    if (idx >= 0) binding.spinnerMaterialColor.setSelection(idx)
                } ?: run { model.color = null }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // ------------------ Color ------------------
        binding.spinnerMaterialColor.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                val selectedColor = parent.getItemAtPosition(pos)?.toString() ?: return
                model.color = selectedColor
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    override fun getItemCount(): Int = list.size

    class MyViewHolder(val binding: ItemSingleMultiBinding) : RecyclerView.ViewHolder(binding.root)
}
