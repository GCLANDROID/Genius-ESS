package com.genius.employee.activity.leaveapplication.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.media.Image;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.genius.employee.R;
import com.genius.employee.activity.leaveapplication.NewLeaveApplicationActivity;
import com.genius.employee.activity.leaveapplication.WorkAndOnDutyApplicationActivity;
import com.genius.employee.activity.leaveapplication.model.MailCC_Model;

import java.util.ArrayList;

public class CCApplicationAdapter extends RecyclerView.Adapter<CCApplicationAdapter.MyViewHolder> {
    Context context;
    ArrayList<MailCC_Model> ccMailList;
    String from;
    public CCApplicationAdapter(Context context,String from, ArrayList<MailCC_Model> ccMailList) {
        this.context = context;
        this.from = from;
        this.ccMailList = ccMailList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView= LayoutInflater.from(parent.getContext()).inflate(R.layout.cc_application_item_layout,parent,false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.edtCCMail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable email) {
                if (isValidEmail(email.toString().trim())){
                    ccMailList.get(position).setCc_mail(email.toString());
                    holder.tvMailErrorMessage.setVisibility(View.GONE);
                } else {
                    holder.tvMailErrorMessage.setVisibility(View.VISIBLE);
                }
            }
        });
        holder.imgDeleteCCMail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ccMailList.size() > 1){
                    if (from.equals("work_onduty")){
                        //((WorkAndOnDutyApplicationActivity)context).removeCCMail(position);
                    } else {
                        ((NewLeaveApplicationActivity)context).removeCCMail(position);
                    }
                } else {
                    holder.edtCCMail.setText("");
                    holder.tvMailErrorMessage.setVisibility(View.GONE);
                    ccMailList.get(position).setCc_mail("");
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return ccMailList.size();
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        TextView tvMailErrorMessage;
        EditText edtCCMail;
        ImageView imgDeleteCCMail;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMailErrorMessage = itemView.findViewById(R.id.tvMailErrorMessage);
            edtCCMail = itemView.findViewById(R.id.edtCCMail);
            imgDeleteCCMail = itemView.findViewById(R.id.imgDeleteCCMail);
        }
    }

    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
