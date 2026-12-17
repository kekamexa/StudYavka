package ru.novsu.studyavka.ui.common;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.novsu.studyavka.R;

/** Адаптер для всех списков приложения (показывает строки RowItem). */
public class RowAdapter extends RecyclerView.Adapter<RowAdapter.Holder> {

    public interface OnRowClick {
        void onClick(RowItem item, int position);
    }

    private static final int TYPE_ROW = 0;
    private static final int TYPE_HEADER = 1;
    private static final int[] COUNT_COLORS = {R.color.unexcused, R.color.excused, R.color.illness};

    private final List<RowItem> items = new ArrayList<>();
    private OnRowClick onClick;

    public void setOnRowClick(OnRowClick listener) {
        onClick = listener;
    }

    public void submit(List<RowItem> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    public RowItem get(int position) {
        return items.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader ? TYPE_HEADER : TYPE_ROW;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_HEADER ? R.layout.item_header : R.layout.item_row;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        RowItem item = items.get(position);
        h.title.setText(item.title);
        if (item.isHeader) {
            return;
        }

        show(h.subtitle, item.subtitle);
        show(h.right, item.right);

        show(h.lead, item.lead);
        h.icon.setVisibility(item.icon != 0 ? View.VISIBLE : View.GONE);
        if (item.icon != 0) {
            h.icon.setImageResource(item.icon);
        }
        h.arrow.setVisibility(item.arrow ? View.VISIBLE : View.GONE);

        // значок статуса
        show(h.pill, item.pill);
        if (item.pill != null) {
            paint(h.pill, ContextCompat.getColor(h.itemView.getContext(), item.pillColor));
        }

        // три цветных счётчика пропусков
        h.counts.setVisibility(item.counts != null ? View.VISIBLE : View.GONE);
        if (item.counts != null) {
            for (int i = 0; i < 3; i++) {
                h.count[i].setText(String.valueOf(item.counts[i]));
                paint(h.count[i], ContextCompat.getColor(h.itemView.getContext(), COUNT_COLORS[i]));
            }
        }

        // полоска-график (например, процент посещаемости студента)
        h.progress.setVisibility(item.progress >= 0 ? View.VISIBLE : View.GONE);
        if (item.progress >= 0) {
            h.progress.setValue(item.progress, item.progressColor);
        }

        h.itemView.setOnClickListener(onClick == null ? null : v -> onClick.onClick(item, h.getBindingAdapterPosition()));
        h.itemView.setClickable(onClick != null);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static void show(TextView view, String text) {
        view.setVisibility(text != null && !text.isEmpty() ? View.VISIBLE : View.GONE);
        view.setText(text);
    }

    /** Значок: светлый фон и насыщенный текст одного цвета. */
    private static void paint(TextView view, int color) {
        view.setTextColor(color);
        view.setBackgroundTintList(ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, 40)));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        TextView subtitle;
        TextView right;
        TextView pill;
        TextView lead;
        ImageView icon;
        ImageView arrow;
        View counts;
        MiniBar progress;
        final TextView[] count = new TextView[3];

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            if (v.findViewById(R.id.tvSubtitle) == null) {
                return; // это заголовок раздела
            }
            subtitle = v.findViewById(R.id.tvSubtitle);
            right = v.findViewById(R.id.tvRight);
            pill = v.findViewById(R.id.tvPill);
            lead = v.findViewById(R.id.tvLead);
            icon = v.findViewById(R.id.ivIcon);
            arrow = v.findViewById(R.id.ivArrow);
            counts = v.findViewById(R.id.layoutCounts);
            progress = v.findViewById(R.id.progressBar);
            count[0] = v.findViewById(R.id.tvCount1);
            count[1] = v.findViewById(R.id.tvCount2);
            count[2] = v.findViewById(R.id.tvCount3);
        }
    }
}
