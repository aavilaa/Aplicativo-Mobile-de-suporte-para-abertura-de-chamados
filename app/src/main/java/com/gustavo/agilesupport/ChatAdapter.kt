package com.gustavo.agilesupport

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gustavo.agilesupport.Sender // Importando o objeto Sender

class ChatAdapter(private val messages: MutableList<Message>) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {


    private val VIEW_TYPE_USER = 1
    private val VIEW_TYPE_AGENT = 2


    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.tv_message_text)
        val avatarAgent: ImageView = itemView.findViewById(R.id.iv_avatar_agent)
        val avatarUser: ImageView = itemView.findViewById(R.id.iv_avatar_user)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layout = R.layout.item_chat_message
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return MessageViewHolder(view)
    }


    override fun getItemCount(): Int = messages.size


    override fun getItemViewType(position: Int): Int {
        return if (messages[position].sender == Sender.USER) {
            VIEW_TYPE_USER
        } else {
            VIEW_TYPE_AGENT
        }
    }


    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.messageText.text = message.text


        if (message.sender == Sender.USER) {

            holder.messageText.setBackgroundResource(R.drawable.bg_bubble_user)
            holder.avatarAgent.visibility = View.GONE
            holder.avatarUser.visibility = View.GONE // Opcional: Mostre se quiser avatar na direita


            val params = holder.messageText.layoutParams as ViewGroup.MarginLayoutParams
            params.marginEnd = 0
            params.marginStart = 60
            holder.messageText.requestLayout()


            holder.messageText.textAlignment = View.TEXT_ALIGNMENT_VIEW_END


            val constraintParams = holder.messageText.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            constraintParams.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
            constraintParams.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.PARENT_ID
            holder.messageText.layoutParams = constraintParams


        } else {

            holder.messageText.setBackgroundResource(R.drawable.bg_bubble_agent)
            holder.avatarAgent.visibility = View.VISIBLE
            holder.avatarUser.visibility = View.GONE


            val params = holder.messageText.layoutParams as ViewGroup.MarginLayoutParams
            params.marginStart = 0
            params.marginEnd = 60
            holder.messageText.requestLayout()


            holder.messageText.textAlignment = View.TEXT_ALIGNMENT_VIEW_START


            val constraintParams = holder.messageText.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            constraintParams.startToStart = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET
            constraintParams.endToEnd = androidx.constraintlayout.widget.ConstraintLayout.LayoutParams.UNSET // Remove a constraint do final
            constraintParams.startToEnd = R.id.iv_avatar_agent // Coloca a constraint após o avatar
            holder.messageText.layoutParams = constraintParams

        }
    }

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}