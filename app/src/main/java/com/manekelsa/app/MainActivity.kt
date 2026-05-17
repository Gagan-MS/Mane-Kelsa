package com.manekelsa.app

import android.app.Activity
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val areas = listOf(
        "ಎಲ್ಲಾ ಪ್ರದೇಶಗಳು",
        "ಬಸವನಗರ",
        "ಮಾರುತಿ ಬೀದಿ",
        "ಕೆರೆ ರಸ್ತೆ",
        "ಶಾಂತಿ ನಗರ",
        "ಗಾಂಧಿ ಚೌಕ",
        "ವಿದ್ಯಾ ನಗರ",
        "ಬಸ್ ನಿಲ್ದಾಣ ರಸ್ತೆ",
        "ಅಂಬೇಡ್ಕರ್ ನಗರ",
        "ಲಕ್ಷ್ಮಿ ಬಡಾವಣೆ"
    )

    private lateinit var contentLayout: LinearLayout
    private lateinit var workerListLayout: LinearLayout
    private lateinit var profilePanel: LinearLayout
    private lateinit var countText: TextView
    private lateinit var areaSpinner: Spinner
    private lateinit var onlyAvailableSwitch: Switch

    private var selectedArea: String? = null
    private var showOnlyAvailable = false
    private var allWorkers: List<Worker> = emptyList()
    private var isObservingWorkers = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLoginScreen()
    }

    private fun showLoginScreen() {
        val scrollView = ScrollView(this).apply {
            background = NatureBackgroundDrawable()
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val screenLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(30), dp(18), dp(30))
        }
        scrollView.addView(
            screenLayout,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val loginLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = resources.getDrawable(R.drawable.login_panel, theme)
            setPadding(dp(18), dp(22), dp(18), dp(22))
        }
        screenLayout.addView(
            loginLayout,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        loginLayout.addView(
            text(
                value = getString(R.string.login_title),
                size = 32f,
                style = Typeface.BOLD,
                textColor = color(R.color.primary_dark)
            )
        )
        loginLayout.addView(
            text(
                value = getString(R.string.login_subtitle),
                size = 17f,
                textColor = color(R.color.text_muted)
            ).withTopMargin(8)
        )

        val usernameInput = loginInput(
            hint = getString(R.string.username_or_phone),
            inputType = InputType.TYPE_CLASS_TEXT
        )
        loginLayout.addView(usernameInput.withTopMargin(26))

        val passwordInput = loginInput(
            hint = getString(R.string.password),
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        loginLayout.addView(passwordInput.withTopMargin(12))

        loginLayout.addView(
            Button(this).apply {
                text = getString(R.string.login_button)
                textSize = 18f
                setTextColor(Color.WHITE)
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.primary_button, theme)
                setOnClickListener {
                    val username = usernameInput.text.toString().trim()
                    val password = passwordInput.text.toString()

                    when {
                        username.isBlank() -> {
                            usernameInput.error = getString(R.string.username_required)
                            usernameInput.requestFocus()
                        }
                        password.isBlank() -> {
                            passwordInput.error = getString(R.string.password_required)
                            passwordInput.requestFocus()
                        }
                        password.length < 4 -> {
                            passwordInput.error = getString(R.string.password_short)
                            passwordInput.requestFocus()
                        }
                        !isStrongPassword(password) -> {
                            passwordInput.error = getString(R.string.password_rules)
                            passwordInput.requestFocus()
                        }
                        else -> openWorkerDirectory()
                    }
                }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply {
                topMargin = dp(18)
            }
        )

        loginLayout.addView(
            Button(this).apply {
                text = getString(R.string.create_account)
                textSize = 17f
                setTextColor(color(R.color.primary_dark))
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.secondary_button, theme)
                setOnClickListener { showRegistrationScreen() }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(12)
            }
        )

        setContentView(scrollView)
    }

    private fun showRegistrationScreen() {
        val scrollView = ScrollView(this).apply {
            background = NatureBackgroundDrawable()
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val screenLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(30), dp(18), dp(30))
        }
        scrollView.addView(
            screenLayout,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val formLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = resources.getDrawable(R.drawable.login_panel, theme)
            setPadding(dp(18), dp(22), dp(18), dp(22))
        }
        screenLayout.addView(
            formLayout,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        formLayout.addView(
            text(
                value = getString(R.string.register_title),
                size = 30f,
                style = Typeface.BOLD,
                textColor = color(R.color.primary_dark)
            )
        )
        formLayout.addView(
            text(
                value = getString(R.string.register_subtitle),
                size = 16f,
                textColor = color(R.color.text_muted)
            ).withTopMargin(8)
        )

        val nameInput = loginInput(
            hint = getString(R.string.full_name),
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME
        )
        formLayout.addView(nameInput.withTopMargin(22))

        val phoneInput = loginInput(
            hint = getString(R.string.phone_number),
            inputType = InputType.TYPE_CLASS_PHONE
        )
        formLayout.addView(phoneInput.withTopMargin(12))

        val passwordInput = loginInput(
            hint = getString(R.string.password),
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        formLayout.addView(passwordInput.withTopMargin(12))

        formLayout.addView(
            Button(this).apply {
                text = getString(R.string.register_button)
                textSize = 18f
                setTextColor(Color.WHITE)
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.primary_button, theme)
                setOnClickListener {
                    val name = nameInput.text.toString().trim()
                    val phone = phoneInput.text.toString().trim()
                    val password = passwordInput.text.toString()

                    when {
                        name.isBlank() -> {
                            nameInput.error = getString(R.string.name_required)
                            nameInput.requestFocus()
                        }
                        phone.length < 10 -> {
                            phoneInput.error = getString(R.string.phone_required)
                            phoneInput.requestFocus()
                        }
                        password.isBlank() -> {
                            passwordInput.error = getString(R.string.password_required)
                            passwordInput.requestFocus()
                        }
                        password.length < 4 -> {
                            passwordInput.error = getString(R.string.password_short)
                            passwordInput.requestFocus()
                        }
                        !isStrongPassword(password) -> {
                            passwordInput.error = getString(R.string.password_rules)
                            passwordInput.requestFocus()
                        }
                        else -> {
                            Toast.makeText(
                                this@MainActivity,
                                getString(R.string.registration_success),
                                Toast.LENGTH_SHORT
                            ).show()
                            openWorkerDirectory()
                        }
                    }
                }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply {
                topMargin = dp(18)
            }
        )

        formLayout.addView(
            Button(this).apply {
                text = getString(R.string.back_to_login)
                textSize = 17f
                setTextColor(color(R.color.primary_dark))
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.secondary_button, theme)
                setOnClickListener { showLoginScreen() }
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(12)
            }
        )

        setContentView(scrollView)
    }

    private fun isStrongPassword(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }
        return hasLetter && hasDigit && hasSpecial
    }

    private fun openWorkerDirectory() {
        buildScreen()

        if (isObservingWorkers) {
            renderProfile()
            renderWorkerList()
            return
        }

        isObservingWorkers = true
        WorkerRepository.observe { workers ->
            allWorkers = workers
            renderProfile()
            renderWorkerList()
        }
    }

    private fun loginInput(hint: String, inputType: Int): EditText {
        return EditText(this).apply {
            this.hint = hint
            this.inputType = inputType
            textSize = 18f
            setSingleLine(true)
            setTextColor(color(R.color.text_main))
            setHintTextColor(color(R.color.text_muted))
            background = resources.getDrawable(R.drawable.card_worker, theme)
            setPadding(dp(14), 0, dp(14), 0)
        }
    }

    private fun buildScreen() {
        val scrollView = ScrollView(this).apply {
            setBackgroundColor(color(R.color.background))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
        }
        scrollView.addView(contentLayout)

        contentLayout.addView(
            text(
                value = getString(R.string.home_title),
                size = 32f,
                style = Typeface.BOLD,
                textColor = color(R.color.primary_dark)
            )
        )
        contentLayout.addView(
            text(
                value = getString(R.string.home_subtitle),
                size = 18f,
                textColor = color(R.color.text_muted)
            ).withTopMargin(4)
        )

        profilePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = resources.getDrawable(R.drawable.profile_panel, theme)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        contentLayout.addView(profilePanel.withTopMargin(20))

        contentLayout.addView(
            text(
                value = getString(R.string.filter_area),
                size = 18f,
                style = Typeface.BOLD,
                textColor = color(R.color.text_main)
            ).withTopMargin(20)
        )

        val areaAdapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_item,
                areas
            ).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }

        areaSpinner = Spinner(this).apply {
            adapter = areaAdapter
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedArea = areas[position].takeUnless { position == 0 }
                    renderWorkerList()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    selectedArea = null
                    renderWorkerList()
                }
            }
        }
        contentLayout.addView(areaSpinner.withTopMargin(8))

        onlyAvailableSwitch = Switch(this).apply {
            text = getString(R.string.only_available)
            textSize = 18f
            setTextColor(color(R.color.text_main))
            setPadding(0, dp(14), 0, dp(14))
            setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
                showOnlyAvailable = checked
                renderWorkerList()
            }
        }
        contentLayout.addView(onlyAvailableSwitch)

        countText = text(
            value = "",
            size = 17f,
            style = Typeface.BOLD,
            textColor = color(R.color.primary_dark)
        )
        contentLayout.addView(countText.withTopMargin(4))

        workerListLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        contentLayout.addView(workerListLayout.withTopMargin(10))

        setContentView(scrollView)
    }

    private fun renderProfile() {
        val worker = allWorkers.firstOrNull { it.id == WorkerRepository.currentWorkerId } ?: return

        profilePanel.removeAllViews()
        profilePanel.addView(
            text(
                value = getString(R.string.worker_profile_title),
                size = 20f,
                style = Typeface.BOLD,
                textColor = color(R.color.primary_dark)
            )
        )
        profilePanel.addView(
            text(
                value = "${worker.name} - ${worker.skill}",
                size = 17f,
                style = Typeface.BOLD,
                textColor = color(R.color.text_main)
            ).withTopMargin(6)
        )
        profilePanel.addView(
            text(
                value = getString(R.string.worker_profile_hint),
                size = 15f,
                textColor = color(R.color.text_muted)
            ).withTopMargin(4)
        )

        val availabilitySwitch = Switch(this).apply {
            text = if (worker.available) {
                getString(R.string.available_today)
            } else {
                getString(R.string.not_available_today)
            }
            textSize = 18f
            setTextColor(color(R.color.text_main))
            isChecked = worker.available
            setPadding(0, dp(10), 0, 0)
            setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
                WorkerRepository.updateAvailability(worker.id, checked)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.status_synced),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        profilePanel.addView(availabilitySwitch)
    }

    private fun renderWorkerList() {
        workerListLayout.removeAllViews()

        val workers = allWorkers
            .asSequence()
            .filter { worker -> !showOnlyAvailable || worker.available }
            .sortedWith(workerSorter())
            .toList()

        countText.text = getString(R.string.workers_found, workers.size)

        if (workers.isEmpty()) {
            workerListLayout.addView(
                text(
                    value = getString(R.string.no_workers),
                    size = 18f,
                    textColor = color(R.color.text_muted)
                ).withTopMargin(16)
            )
            return
        }

        workers.forEach { worker ->
            workerListLayout.addView(workerCard(worker).withTopMargin(10))
        }
    }

    private fun workerSorter(): Comparator<Worker> {
        val area = selectedArea
        return compareBy<Worker> { worker ->
            if (area == null || worker.area == area) 0 else 1
        }.thenBy { worker ->
            worker.streetOrder
        }.thenBy { worker ->
            worker.name
        }
    }

    private fun workerCard(worker: Worker): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = resources.getDrawable(R.drawable.card_worker, theme)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        topRow.addView(workerAvatar(worker))

        val nameBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        nameBlock.addView(
            text(
                value = worker.name,
                size = 20f,
                style = Typeface.BOLD,
                textColor = color(R.color.text_main)
            )
        )
        nameBlock.addView(
            text(
                value = "${worker.skill} - ${worker.area}",
                size = 16f,
                textColor = color(R.color.text_muted)
            ).withTopMargin(2)
        )
        topRow.addView(
            nameBlock,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(12)
            }
        )
        card.addView(topRow)

        card.addView(
            text(
                value = if (worker.available) {
                    getString(R.string.available_today)
                } else {
                    getString(R.string.not_available_today)
                },
                size = 17f,
                style = Typeface.BOLD,
                textColor = if (worker.available) color(R.color.primary) else Color.rgb(142, 70, 47)
            ).withTopMargin(12)
        )

        val info = "${getString(R.string.daily_rate)}: ₹${worker.dailyRate}    " +
            "${getString(R.string.rating)}: ${worker.rating}"
        card.addView(
            text(
                value = info,
                size = 16f,
                textColor = color(R.color.text_main)
            ).withTopMargin(6)
        )

        val availabilitySwitch = Switch(this).apply {
            text = getString(R.string.available_today)
            textSize = 16f
            setTextColor(color(R.color.text_main))
            isChecked = worker.available
            setPadding(0, dp(10), 0, 0)
            setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
                WorkerRepository.updateAvailability(worker.id, checked)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.status_synced),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        card.addView(availabilitySwitch)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        actionRow.addView(
            Button(this).apply {
                text = getString(R.string.call_worker)
                textSize = 16f
                setTextColor(Color.WHITE)
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.primary_button, theme)
                setOnClickListener { dialWorker(worker) }
            },
            LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                marginEnd = dp(8)
            }
        )
        actionRow.addView(
            Button(this).apply {
                text = getString(R.string.thumbs_up)
                textSize = 16f
                setTextColor(color(R.color.primary_dark))
                setAllCaps(false)
                background = resources.getDrawable(R.drawable.secondary_button, theme)
                setOnClickListener { WorkerRepository.addThumbUp(worker.id) }
            },
            LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                marginStart = dp(8)
            }
        )
        card.addView(actionRow.withTopMargin(12))

        if (worker.available) {
            card.addView(
                Button(this).apply {
                    text = getString(R.string.send_location)
                    textSize = 16f
                    setTextColor(Color.WHITE)
                    setAllCaps(false)
                    background = resources.getDrawable(R.drawable.primary_button, theme)
                    setOnClickListener { sendLocation(worker) }
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(52)
                ).apply {
                    topMargin = dp(10)
                }
            )
        } else {
            card.addView(
                text(
                    value = getString(R.string.location_only_available),
                    size = 15f,
                    textColor = color(R.color.text_muted)
                ).withTopMargin(10)
            )
        }

        return card
    }

    private fun workerAvatar(worker: Worker): TextView {
        val background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(worker.photoColor)
        }

        return TextView(this).apply {
            text = worker.initial
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = getString(R.string.photo_description)
            this.background = background
            layoutParams = LinearLayout.LayoutParams(dp(62), dp(62))
        }
    }

    private fun dialWorker(worker: Worker) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${worker.phoneNumber}"))
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, getString(R.string.call_unavailable), Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendLocation(worker: Worker) {
        val message = getString(
            R.string.location_message,
            worker.name,
            "https://maps.google.com/?q=12.9716,77.5946"
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_location_title)))
    }

    private fun text(
        value: String,
        size: Float,
        style: Int = Typeface.NORMAL,
        textColor: Int
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            typeface = Typeface.create(Typeface.DEFAULT, style)
            setTextColor(textColor)
            includeFontPadding = true
            setLineSpacing(0f, 1.08f)
        }
    }

    private fun color(id: Int): Int = resources.getColor(id, theme)

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).roundToInt()
    }

    private fun <T : View> T.withTopMargin(top: Int): T {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
        }
        return this
    }
}

data class Worker(
    val id: Int,
    val name: String,
    val initial: String,
    val skill: String,
    val area: String,
    val streetOrder: Int,
    val dailyRate: Int,
    val phoneNumber: String,
    var rating: Int,
    var available: Boolean,
    val photoColor: Int
)

object WorkerRepository {
    const val currentWorkerId = 1

    private val listeners = mutableListOf<(List<Worker>) -> Unit>()
    private val workers = mutableListOf(
        Worker(
            id = 1,
            name = "ಶಾಂತಾ",
            initial = "ಶಾ",
            skill = "ಮನೆ ಸ್ವಚ್ಛತೆ",
            area = "ಬಸವನಗರ",
            streetOrder = 1,
            dailyRate = 650,
            phoneNumber = "9876543210",
            rating = 24,
            available = true,
            photoColor = Color.rgb(20, 108, 90)
        ),
        Worker(
            id = 2,
            name = "ಮಂಜುನಾಥ",
            initial = "ಮ",
            skill = "ತೋಟಗಾರಿಕೆ",
            area = "ಮಾರುತಿ ಬೀದಿ",
            streetOrder = 2,
            dailyRate = 800,
            phoneNumber = "9876501234",
            rating = 18,
            available = true,
            photoColor = Color.rgb(172, 91, 46)
        ),
        Worker(
            id = 3,
            name = "ಲಕ್ಷ್ಮಿ",
            initial = "ಲ",
            skill = "ಪಾತ್ರೆ ತೊಳೆಯುವುದು",
            area = "ಕೆರೆ ರಸ್ತೆ",
            streetOrder = 3,
            dailyRate = 500,
            phoneNumber = "9876512345",
            rating = 31,
            available = false,
            photoColor = Color.rgb(91, 84, 154)
        ),
        Worker(
            id = 4,
            name = "ರಮೇಶ್",
            initial = "ರ",
            skill = "ಮನೆ ದುರಸ್ತಿ",
            area = "ಶಾಂತಿ ನಗರ",
            streetOrder = 4,
            dailyRate = 900,
            phoneNumber = "9876523456",
            rating = 15,
            available = true,
            photoColor = Color.rgb(40, 116, 166)
        ),
        Worker(
            id = 5,
            name = "ಫಾತಿಮಾ",
            initial = "ಫಾ",
            skill = "ಅಡುಗೆ ಸಹಾಯ",
            area = "ಬಸವನಗರ",
            streetOrder = 5,
            dailyRate = 700,
            phoneNumber = "9876534567",
            rating = 27,
            available = true,
            photoColor = Color.rgb(181, 84, 116)
        ),
        Worker(
            id = 6,
            name = "ಸುರೇಶ್",
            initial = "ಸು",
            skill = "ಪೇಂಟಿಂಗ್",
            area = "ಗಾಂಧಿ ಚೌಕ",
            streetOrder = 6,
            dailyRate = 950,
            phoneNumber = "9876545678",
            rating = 12,
            available = true,
            photoColor = Color.rgb(111, 84, 52)
        ),
        Worker(
            id = 7,
            name = "ಪಾರ್ವತಿ",
            initial = "ಪಾ",
            skill = "ಬಟ್ಟೆ ತೊಳೆಯುವುದು",
            area = "ವಿದ್ಯಾ ನಗರ",
            streetOrder = 7,
            dailyRate = 550,
            phoneNumber = "9876556789",
            rating = 22,
            available = false,
            photoColor = Color.rgb(28, 132, 120)
        ),
        Worker(
            id = 8,
            name = "ಇರ್ಫಾನ್",
            initial = "ಇ",
            skill = "ಎಲೆಕ್ಟ್ರಿಕ್ ಕೆಲಸ",
            area = "ಬಸ್ ನಿಲ್ದಾಣ ರಸ್ತೆ",
            streetOrder = 8,
            dailyRate = 1000,
            phoneNumber = "9876567890",
            rating = 19,
            available = true,
            photoColor = Color.rgb(72, 99, 172)
        ),
        Worker(
            id = 9,
            name = "ಗೀತಾ",
            initial = "ಗೀ",
            skill = "ಮಕ್ಕಳ ನೋಡಿಕೊಳ್ಳುವುದು",
            area = "ಅಂಬೇಡ್ಕರ್ ನಗರ",
            streetOrder = 9,
            dailyRate = 750,
            phoneNumber = "9876578901",
            rating = 28,
            available = true,
            photoColor = Color.rgb(166, 76, 122)
        ),
        Worker(
            id = 10,
            name = "ಶಿವಕುಮಾರ್",
            initial = "ಶಿ",
            skill = "ನೀರಿನ ಪೈಪ್ ಕೆಲಸ",
            area = "ಲಕ್ಷ್ಮಿ ಬಡಾವಣೆ",
            streetOrder = 10,
            dailyRate = 900,
            phoneNumber = "9876589012",
            rating = 16,
            available = false,
            photoColor = Color.rgb(58, 135, 77)
        ),
        Worker(
            id = 11,
            name = "ನಾಗರತ್ನ",
            initial = "ನಾ",
            skill = "ಮನೆ ಸ್ವಚ್ಛತೆ",
            area = "ಮಾರುತಿ ಬೀದಿ",
            streetOrder = 11,
            dailyRate = 620,
            phoneNumber = "9876590123",
            rating = 34,
            available = true,
            photoColor = Color.rgb(198, 132, 47)
        ),
        Worker(
            id = 12,
            name = "ಪ್ರಕಾಶ್",
            initial = "ಪ್ರ",
            skill = "ತೆಂಗಿನ ಮರ ಸ್ವಚ್ಛತೆ",
            area = "ಕೆರೆ ರಸ್ತೆ",
            streetOrder = 12,
            dailyRate = 850,
            phoneNumber = "9876601234",
            rating = 14,
            available = true,
            photoColor = Color.rgb(96, 84, 156)
        ),
        Worker(
            id = 13,
            name = "ಸಾವಿತ್ರಿ",
            initial = "ಸಾ",
            skill = "ಅಡುಗೆ ಸಹಾಯ",
            area = "ಶಾಂತಿ ನಗರ",
            streetOrder = 13,
            dailyRate = 720,
            phoneNumber = "9876612345",
            rating = 25,
            available = true,
            photoColor = Color.rgb(186, 82, 80)
        ),
        Worker(
            id = 14,
            name = "ಹನುಮಂತ",
            initial = "ಹ",
            skill = "ತೋಟಗಾರಿಕೆ",
            area = "ಗಾಂಧಿ ಚೌಕ",
            streetOrder = 14,
            dailyRate = 780,
            phoneNumber = "9876623456",
            rating = 21,
            available = false,
            photoColor = Color.rgb(42, 111, 92)
        ),
        Worker(
            id = 15,
            name = "ಕಮಲಾ",
            initial = "ಕ",
            skill = "ಹಿರಿಯರ ನೋಡಿಕೊಳ್ಳುವುದು",
            area = "ವಿದ್ಯಾ ನಗರ",
            streetOrder = 15,
            dailyRate = 800,
            phoneNumber = "9876634567",
            rating = 30,
            available = true,
            photoColor = Color.rgb(132, 89, 154)
        )
    )

    fun observe(listener: (List<Worker>) -> Unit) {
        listeners += listener
        listener(snapshot())
    }

    fun updateAvailability(workerId: Int, available: Boolean) {
        workers.firstOrNull { it.id == workerId }?.available = available
        notifyChange()
    }

    fun addThumbUp(workerId: Int) {
        val worker = workers.firstOrNull { it.id == workerId } ?: return
        worker.rating += 1
        notifyChange()
    }

    private fun notifyChange() {
        val latest = snapshot()
        listeners.forEach { listener -> listener(latest) }
    }

    private fun snapshot(): List<Worker> {
        return workers.map { worker -> worker.copy() }
    }
}

class NatureBackgroundDrawable : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val width = bounds.width().toFloat()
        val height = bounds.height().toFloat()

        drawSky(canvas, width, height)
        drawSun(canvas, width)
        drawHills(canvas, width, height)
        drawGrass(canvas, width, height)
        drawTrees(canvas, width, height)
    }

    private fun drawSky(canvas: Canvas, width: Float, height: Float) {
        val top = Color.rgb(126, 204, 235)
        val middle = Color.rgb(190, 231, 217)
        val bottom = Color.rgb(246, 236, 178)
        paint.shader = android.graphics.LinearGradient(
            0f,
            0f,
            0f,
            height * 0.72f,
            intArrayOf(top, middle, bottom),
            floatArrayOf(0f, 0.58f, 1f),
            android.graphics.Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null
    }

    private fun drawSun(canvas: Canvas, width: Float) {
        paint.color = Color.rgb(255, 198, 82)
        canvas.drawCircle(width * 0.80f, width * 0.22f, width * 0.12f, paint)
        paint.color = Color.argb(68, 255, 218, 114)
        canvas.drawCircle(width * 0.80f, width * 0.22f, width * 0.18f, paint)
    }

    private fun drawHills(canvas: Canvas, width: Float, height: Float) {
        paint.color = Color.rgb(62, 138, 98)
        canvas.drawOval(
            RectF(-width * 0.35f, height * 0.48f, width * 0.72f, height * 0.86f),
            paint
        )
        paint.color = Color.rgb(34, 116, 82)
        canvas.drawOval(
            RectF(width * 0.22f, height * 0.44f, width * 1.28f, height * 0.87f),
            paint
        )
        paint.color = Color.rgb(88, 158, 92)
        canvas.drawOval(
            RectF(-width * 0.12f, height * 0.58f, width * 1.12f, height * 0.96f),
            paint
        )
    }

    private fun drawGrass(canvas: Canvas, width: Float, height: Float) {
        paint.color = Color.rgb(38, 120, 74)
        canvas.drawRect(0f, height * 0.73f, width, height, paint)
        paint.color = Color.rgb(96, 168, 86)
        canvas.drawOval(
            RectF(-width * 0.16f, height * 0.68f, width * 1.16f, height * 1.04f),
            paint
        )
    }

    private fun drawTrees(canvas: Canvas, width: Float, height: Float) {
        drawTree(canvas, width * 0.12f, height * 0.71f, width * 0.11f)
        drawTree(canvas, width * 0.88f, height * 0.69f, width * 0.13f)
        drawTree(canvas, width * 0.72f, height * 0.76f, width * 0.08f)
    }

    private fun drawTree(canvas: Canvas, x: Float, groundY: Float, size: Float) {
        paint.color = Color.rgb(104, 71, 45)
        canvas.drawRoundRect(
            RectF(x - size * 0.10f, groundY - size * 0.68f, x + size * 0.10f, groundY),
            size * 0.05f,
            size * 0.05f,
            paint
        )
        paint.color = Color.rgb(22, 105, 61)
        canvas.drawCircle(x, groundY - size * 0.82f, size * 0.42f, paint)
        paint.color = Color.rgb(41, 133, 70)
        canvas.drawCircle(x - size * 0.25f, groundY - size * 0.66f, size * 0.34f, paint)
        canvas.drawCircle(x + size * 0.25f, groundY - size * 0.66f, size * 0.34f, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = android.graphics.PixelFormat.OPAQUE
}
