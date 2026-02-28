package com.example.project2;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

public class WeightAdapter extends BaseAdapter {

    private final Context context;
    private Cursor cursor;

    public WeightAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) cursor.close();
        cursor = newCursor;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return (cursor == null) ? 0 : cursor.getCount();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        if (cursor == null) return 0;
        cursor.moveToPosition(position);
        int idIndex = cursor.getColumnIndex("id");
        return cursor.getLong(idIndex);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (cursor == null) return convertView;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.grid_item_weight, parent, false);
        }

        cursor.moveToPosition(position);

        TextView tvDate = convertView.findViewById(R.id.tvItemDate);
        TextView tvWeight = convertView.findViewById(R.id.tvItemWeight);

        String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
        double weight = cursor.getDouble(cursor.getColumnIndexOrThrow("weight"));

        tvDate.setText(date);
        tvWeight.setText(String.valueOf(weight));

        return convertView;
    }
}