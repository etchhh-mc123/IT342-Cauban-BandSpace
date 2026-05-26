package edu.cit.cauban.bandspace

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import edu.cit.cauban.bandspace.model.Studio

class StudioAdapter(private var studios: List<Studio>) : RecyclerView.Adapter<StudioAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudioName)
        val tvPrice: TextView = view.findViewById(R.id.tvStudioPrice)
        val tvDesc: TextView = view.findViewById(R.id.tvStudioDescription)
        val tvCapacity: TextView = view.findViewById(R.id.tvStudioCapacity)
        val tvGear: TextView = view.findViewById(R.id.tvStudioGear)
        val btnViewBook: Button = view.findViewById(R.id.btnViewBook)
        val ivStudioImage: ImageView = view.findViewById(R.id.ivStudioImage)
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

        // Load room photo or show placeholder
        if (!studio.imageUrl.isNullOrBlank()) {
            val rawUrl = studio.imageUrl.trim()
            val fullUrl = if (rawUrl.startsWith("http")) {
                // If it already has http, but it's localhost (from web), change it to 10.0.2.2 for emulator
                rawUrl.replace("localhost", "10.0.2.2")
            } else {
                edu.cit.cauban.bandspace.api.RetrofitClient.BASE_URL + rawUrl.removePrefix("/")
            }
            
            android.util.Log.d("StudioAdapter", "Loading image for studio ${studio.name}: $fullUrl")
            Glide.with(holder.itemView.context)
                .load(fullUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(object : com.bumptech.glide.request.target.CustomViewTarget<ImageView, android.graphics.drawable.Drawable>(holder.ivStudioImage) {
                    override fun onLoadFailed(errorDrawable: android.graphics.drawable.Drawable?) {
                        android.util.Log.e("StudioAdapter", "onLoadFailed for ${studio.name}")
                        view.scaleType = ImageView.ScaleType.CENTER
                        view.setColorFilter(Color.parseColor("#4B5563"))
                        view.setImageResource(android.R.drawable.ic_menu_gallery)
                    }

                    override fun onResourceReady(
                        resource: android.graphics.drawable.Drawable,
                        transition: com.bumptech.glide.request.transition.Transition<in android.graphics.drawable.Drawable>?
                    ) {
                        android.util.Log.d("StudioAdapter", "onResourceReady for ${studio.name}")
                        view.clearColorFilter()
                        view.scaleType = ImageView.ScaleType.CENTER_CROP
                        view.setImageDrawable(resource)
                    }

                    override fun onResourceCleared(placeholder: android.graphics.drawable.Drawable?) {
                        android.util.Log.d("StudioAdapter", "onResourceCleared for ${studio.name}")
                        view.scaleType = ImageView.ScaleType.CENTER
                        view.setColorFilter(Color.parseColor("#4B5563"))
                        view.setImageResource(android.R.drawable.ic_menu_gallery)
                    }
                })
        } else {
            Glide.with(holder.itemView.context).clear(holder.ivStudioImage)
            holder.ivStudioImage.scaleType = ImageView.ScaleType.CENTER
            holder.ivStudioImage.setImageResource(android.R.drawable.ic_menu_gallery)
            holder.ivStudioImage.setColorFilter(Color.parseColor("#4B5563"))
        }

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
                    putExtra("STUDIO_PRICE", studio.pricePerHour)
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