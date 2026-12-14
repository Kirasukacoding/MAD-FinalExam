package com.example.finalexam;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    List<Product> productList;
    interface OnItemClickListener {
        void onClick(Product product);
    }
    OnItemClickListener listener;
    public ProductAdapter(List<Product> productList, OnItemClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);
        if (product.imageUri != null && !product.imageUri.isEmpty()) {
            try {
                holder.imgProduct.setImageURI(Uri.parse(product.imageUri));
            } catch (Exception e) {
                holder.imgProduct.setImageResource(R.drawable.ic_product_placeholder);
            }
        } else {
            holder.imgProduct.setImageResource(R.drawable.ic_product_placeholder);
        }
        holder.tvName.setText(product.name);
        holder.tvTypeStock.setText("Type: " + product.type + ", Stock: " + product.quantity);
        holder.tvNormalPrice.setText("Price: " + formatPrice(product.price));
        if (product.discountPercent > 0 && product.discountActive) {
            holder.tvDiscountPrice.setVisibility(View.VISIBLE);
            holder.tvDiscountPrice.setText("Discount Price: " + formatPrice(product.getDiscountPrice())
                    + " (-" + formatPercent(product.discountPercent) + ")");
        } else {
            holder.tvDiscountPrice.setVisibility(View.GONE);
        }
        if (product.discountPercent > 0) {
            holder.tvDiscountNote.setVisibility(View.VISIBLE);
            holder.tvDiscountNote.setText("Discount " + formatPercent(product.discountPercent)
                    + " - " + discountDateText(product));
        } else {
            holder.tvDiscountNote.setVisibility(View.GONE);
        }
        holder.itemView.setOnClickListener(view -> {
            if (listener != null) {
                listener.onClick(product);
            }
        });
    }
    @Override
    public int getItemCount() {
        return productList.size();
    }
    public void setProductList(List<Product> newList) {
        productList = newList;
        notifyDataSetChanged();
    }
    private String discountDateText(Product product) {
        String start = product.discountStartDate;
        String end = product.discountEndDate;
        if (start == null && end == null) {
            return "always";
        }
        if (start != null && start.equals(end)) {
            return "on " + DateUtil.toDisplay(start);
        }
        if (start != null && end != null) {
            return DateUtil.toDisplay(start) + " to " + DateUtil.toDisplay(end);
        }
        if (start != null) {
            return "from " + DateUtil.toDisplay(start);
        }
        return "until " + DateUtil.toDisplay(end);
    }
    private String formatPrice(double price) {
        return "Rp " + String.format("%.0f", price);
    }
    private String formatPercent(double percent) {
        if (percent == (int) percent) {
            return (int) percent + "%";
        }
        return percent + "%";
    }
    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvTypeStock, tvNormalPrice, tvDiscountPrice, tvDiscountNote;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvTypeStock = itemView.findViewById(R.id.tvTypeStock);
            tvNormalPrice = itemView.findViewById(R.id.tvNormalPrice);
            tvDiscountPrice = itemView.findViewById(R.id.tvDiscountPrice);
            tvDiscountNote = itemView.findViewById(R.id.tvDiscountNote);
        }
    }
}
