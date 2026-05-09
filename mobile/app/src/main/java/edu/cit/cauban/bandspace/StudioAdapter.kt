package edu.cit.cauban.bandspace

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import edu.cit.cauban.bandspace.model.Studio

class StudioAdapter(private var studios: List<Studio>) : RecyclerView.Adapter<StudioAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudioName)
        val tvPrice: TextView = view.findViewById(R.id.tvStudioPrice)
        val tvDesc: TextView = view.findViewById(R.id.tvStudioDescription)
        val tvCapacity: TextView = view.findViewById(R.id.tvStudioCapacity)
        val tvGear: TextView = view.findViewById(R.id.tvStudioGear)
        val btnViewBook: Button = view.findViewById(R.id.btnViewBook)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_studio_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val studio = studios[position]
        holder.tvName.text = studio.name
        holder.tvPrice.text = "₱${studio.pricePerHour}/hr"
        holder.tvDesc.text = studio.description
        holder.tvCapacity.text = Html.fromHtml("<b>Capacity:</b> ${studio.capacity} persons", Html.FROM_HTML_MODE_COMPACT)

        val gearInfo = studio.equipmentList ?: "Not specified"
        holder.tvGear.text = Html.fromHtml("<b>Gear:</b> $gearInfo", Html.FROM_HTML_MODE_COMPACT)

        if (studio.status == "MAINTENANCE") {
            holder.btnViewBook.text = "Unavailable"
            holder.btnViewBook.isEnabled = false
            holder.btnViewBook.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BCAAAA"))
        } else {
            holder.btnViewBook.text = "View & Book"
            holder.btnViewBook.isEnabled = true
            holder.btnViewBook.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#800000"))

            // NEW: The click listener to launch the booking screen[cite: 10]
            holder.btnViewBook.setOnClickListener {
                val context = holder.itemView.context
                val intent = Intent(context, BookingActivity::class.java).apply {
                    putExtra("STUDIO_ID", studio.id)
                    putExtra("STUDIO_NAME", studio.name)
                }
                context.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = studios.size

    fun updateList(newList: List<Studio>) {
        studios = newList
        notifyDataSetChanged()
    }
}