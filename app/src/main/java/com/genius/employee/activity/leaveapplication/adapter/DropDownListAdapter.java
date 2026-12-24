package com.genius.employee.activity.leaveapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.model.DropDownListModel;

import java.util.ArrayList;

public class DropDownListAdapter extends ArrayAdapter<DropDownListModel> {

    private Context context;
    private ArrayList<DropDownListModel> list;

    public DropDownListAdapter(Context context, ArrayList<DropDownListModel> list) {
        super(context, 0,list);
        this.context = context;
        this.list = list;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        return getCustomView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {

        return getCustomView(position, convertView, parent);
    }

    private View getCustomView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_dropdown_list, parent, false);

            holder = new ViewHolder();

            holder.txtName = convertView.findViewById(R.id.txtName);

            convertView.setTag(holder);

        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        DropDownListModel model = list.get(position);

        holder.txtName.setText(model.getName());

        return convertView;
    }

    private static class ViewHolder {
        TextView txtName;
    }
}