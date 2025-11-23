package com.gustavo.agilesupport

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import com.google.android.material.textfield.TextInputEditText

class SuggestionActivity : AppCompatActivity() {

    private lateinit var scrollList: NestedScrollView
    private lateinit var scrollContent: NestedScrollView
    private lateinit var tvContentTitle: TextView
    private lateinit var tvContentSteps: TextView
    private lateinit var etSearchInput: TextInputEditText

    private val problemButtons = mutableMapOf<Button, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_suggestion)

        // Inicialização dos componentes
        scrollList = findViewById(R.id.scroll_list)
        scrollContent = findViewById(R.id.scroll_content)
        tvContentTitle = findViewById(R.id.tv_content_title)
        tvContentSteps = findViewById(R.id.tv_content_steps)
        etSearchInput = findViewById(R.id.et_search_input)

        setupProblemButtons()
        setupSearchLogic()

        // Lógica do botão de Voltar (seta no topo)
        // O ID correto para esta tela DEVE SER iv_back_history, mas estamos usando iv_back como no seu código para evitar quebrar o layout.
        findViewById<ImageView>(R.id.iv_back_history)?.setOnClickListener {
            // Se estiver vendo o conteúdo da solução, volta para a lista.
            if (scrollContent.visibility == View.VISIBLE) {
                showProblemList()
            } else {
                // Se estiver na lista principal, fecha a Activity
                finish()
            }
        }

        // Se você usou o ID iv_back no seu XML, use o código abaixo e remova o bloco acima:
        /*
        findViewById<ImageView>(R.id.iv_back)?.setOnClickListener {
            if (scrollContent.visibility == View.VISIBLE) {
                showProblemList()
            } else {
                finish()
            }
        }
        */

        // Botão para voltar para a lista de problemas (dentro do conteúdo)
        findViewById<Button>(R.id.btn_back_to_list)?.setOnClickListener {
            showProblemList()
        }

        // Botão para abrir o chamado (dentro do conteúdo)
        findViewById<Button>(R.id.btn_open_call_from_guide)?.setOnClickListener {
            startActivity(Intent(this, DetailActivity::class.java))
        }
    }

    private fun setupProblemButtons() {

        val problemsMap = mapOf(
            R.id.btn_problem_internet to arrayOf(
                "PC Sem Acesso à Internet",
                "1. Verifique o cabo de rede: Certifique-se de que o cabo (RJ-45) está bem plugado no PC e no roteador. Tente reconectar.\n\n2. Reinicie o PC: Um reboot simples pode resolver. Salve seus arquivos e reinicie.\n\n3. Verifique as luzes: Se as luzes do adaptador de rede estiverem apagadas, o problema pode ser físico (cabo ou porta).\n\n4. Tente o Wi-Fi: Se estiver no cabo, tente se conectar via Wi-Fi para isolar a falha."
            ),
            R.id.btn_problem_printer to arrayOf(
                "Impressora Não Está Imprimindo",
                "1. Verifique o papel: O papel está corretamente inserido e não há atolamento?\n\n2. Reinicie a impressora: Desligue e ligue a impressora. Às vezes o buffer de impressão precisa ser limpo.\n\n3. Fila de Impressão: No Windows, vá em 'Serviços' e reinicie o serviço 'Spooler de Impressão'.\n\n4. Nível de Tinta/Toner: Verifique se o consumível não está vazio. Se tudo falhar, chame o suporte."
            ),
            R.id.btn_problem_performance to arrayOf(
                "Computador Lento ou Congelado",
                "1. Reinicie: Um simples reboot pode resolver a lentidão causada por uso prolongado.\n\n2. Gerenciador de Tarefas: Pressione Ctrl+Shift+Esc e feche os programas que estão consumindo muita CPU ou Memória.\n\n3. Vírus/Malware: Execute uma varredura rápida com seu antivírus.\n\n4. Espaço em Disco: Verifique se o disco rígido (C:) não está com o espaço quase esgotado. Mantenha pelo menos 10% de espaço livre."
            ),
            R.id.btn_problem_password to arrayOf(
                "Esqueci Minha Senha de Rede/Sistema",
                "1. Tente sua senha antiga: Muitas vezes a memória nos falha. Tente a última senha que você lembra.\n\n2. Redefinição de Senha (Self-Service): Se sua empresa tiver um portal de auto-atendimento de senhas, use-o.\n\n3. Contato com o TI: Se for uma senha de sistema crítica, entre em contato imediatamente com o suporte para redefinição manual e segura."
            ),
            R.id.btn_problem_email to arrayOf(
                "E-mail Não Está Enviando/Recebendo",
                "1. Verifique sua conexão: O PC está conectado à internet? (Veja o guia de Internet).\n\n2. Configurações: Verifique se as configurações de servidor (SMTP/IMAP ou POP3) estão corretas.\n\n3. Espaço: Sua caixa de entrada não está cheia? Esvazie o lixo e pastas antigas.\n\n4. Webmail: Tente acessar o e-mail pelo navegador. Se funcionar, o problema é no aplicativo (Outlook, etc.)."
            ),
            R.id.btn_problem_monitor to arrayOf(
                "Monitor Não Liga/Tela Preta",
                "1. Verifique a energia: Certifique-se de que o cabo de energia do monitor está bem conectado.\n\n2. Reinicie o PC: O problema pode ser no sistema operacional. Tente reiniciar o computador.\n\n3. Verifique o cabo de vídeo: Certifique-se de que o cabo (HDMI, DisplayPort, etc.) está firme tanto no monitor quanto no computador.\n\n4. Tente uma fonte externa: Se possível, conecte um notebook ou outra fonte de vídeo ao monitor para ver se ele funciona."
            )
        )

        problemsMap.forEach { (buttonId, data) ->
            val button = findViewById<Button>(buttonId)
            if (button != null) {
                problemButtons[button] = data[0]
                button.setOnClickListener {
                    displaySolution(data[0], data[1])
                }
            }
        }
    }

    private fun setupSearchLogic() {
        etSearchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterButtons(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filterButtons(query: String) {
        val lowerCaseQuery = query.toLowerCase().trim()

        problemButtons.forEach { (button, title) ->
            if (title.toLowerCase().contains(lowerCaseQuery) || lowerCaseQuery.isEmpty()) {
                button.visibility = View.VISIBLE
            } else {
                button.visibility = View.GONE
            }
        }
    }

    private fun displaySolution(title: String, steps: String) {
        tvContentTitle.text = title
        tvContentSteps.text = steps

        scrollList.visibility = View.GONE
        scrollContent.visibility = View.VISIBLE
    }

    private fun showProblemList() {
        scrollContent.visibility = View.GONE
        scrollList.visibility = View.VISIBLE
        etSearchInput.setText("")
    }
}