package com.cafarovceyxun.anamuslim.activities

import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.cafarovceyxun.anamuslim.compose.screens.GreetingSplash
import com.cafarovceyxun.anamuslim.compose.screens.MainScreen
import com.cafarovceyxun.anamuslim.compose.navigation.DuaDeepLinkHost
import com.cafarovceyxun.anamuslim.utils.link.DuaDeepLinkRouter
import com.cafarovceyxun.anamuslim.compose.theme.QuranAppTheme
import com.cafarovceyxun.anamuslim.compose.utils.LocalAppLocale
import com.cafarovceyxun.anamuslim.compose.utils.appLocaleFlow
import com.cafarovceyxun.anamuslim.compose.utils.wrapContextWithAppLocale
import com.cafarovceyxun.anamuslim.utils.sharedPrefs.SPAppConfigs
import com.cafarovceyxun.anamuslim.utils.app.AppActions.checkForCrashLogs
import com.cafarovceyxun.anamuslim.utils.app.AppActions.scheduleActions
import com.cafarovceyxun.anamuslim.utils.app.UpdateManager
import com.cafarovceyxun.anamuslim.compose.screens.onboarding.OnboardingGate
import com.cafarovceyxun.anamuslim.compose.utils.preferences.AppPreferences
import com.cafarovceyxun.anamuslim.utils.sharedPrefs.SPAppActions
import com.cafarovceyxun.anamuslim.views.reader.updateAllVotdWidgets

import android.view.KeyEvent
import com.cafarovceyxun.anamuslim.viewModels.HadithViewModel
import com.cafarovceyxun.anamuslim.viewModels.handleKeyEvent
import com.cafarovceyxun.anamuslim.viewModels.ReaderViewModel
import androidx.activity.viewModels
import com.cafarovceyxun.anamuslim.utils.reader.ReaderLaunchParams
import kotlinx.coroutines.flow.MutableStateFlow

import com.cafarovceyxun.anamuslim.utils.reader.ReaderIntentHandler

class MainActivity : ComponentActivity() {
    private val readerVm: ReaderViewModel by viewModels()
    private val hadithVm: HadithViewModel by viewModels()

    private val readerLaunchParamsFlow = MutableStateFlow<ReaderLaunchParams?>(null)

    /** The stored language this instance was built against — see the recreate in [onCreate]. */
    private var languageTagAtCreate: String? = null

    // Below API 33 nothing applies the chosen language to this activity on its own: the platform
    // has no per-app language, and AppCompat's backport only reaches `AppCompatActivity`s (the
    // legacy `BaseActivity` screens), never a plain `ComponentActivity` like this one.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapContextWithAppLocale(newBase))

        // Sistemin şrift miqyası (Ayarlar → Şrift ölçüsü) bu Activity-də 1-ə kilidlənir — digər
        // ekranlarda `BaseActivity` eyni şeyi edir, bu isə `ComponentActivity` olduğu üçün kilidsiz
        // qalmışdı. Nəticədə əsas ekran, Quran, Hədis və Ayarlar sekmələrində yazı ölçüsü tətbiqin
        // «Yazı ölçüsü» ayarı × sistem miqyası idi: telefonda şrift 2.0×-ə qaldırılanda ayarın ən kiçik
        // dəyəri (80%) də yazını 1.6 dəfə böyüdürdü və kiçiltmə «işləmirdi». İndi ölçünü yalnız
        // tətbiq ayarı təyin edir (vidcetlərdə də belədir — `WidgetTextScale.kt`).
        //
        // Override konfiqurasiyası (`updateConfiguration` yox): qlobal konfiqurasiyanın üstünə
        // **delta** kimi qoyulur, ona görə şrift dəyişəndə Activity yenidən qurulsa da, dialoq və
        // vərəqlər (onlar Activity kontekstini işlədir) də daxil olmaqla qüvvədə qalır. Resurslara ilk
        // müraciətdən əvvəl çağırılmalıdır — `attachBaseContext` məhz o yerdir.
        applyOverrideConfiguration(Configuration().apply { fontScale = 1f })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        // Dua/Əsma dərin linki **əvvəl** yoxlanılır: `anamuslim://` sxemi oxucununku deyil, yəni
        // ikisi eyni intent-ə iddia etmir. Link bizim deyilsə `open` `false` qaytarır və axın
        // aşağıdakı oxucu yoxlamasına keçir.
        if (DuaDeepLinkRouter.open(intent.dataString)) return

        val params = ReaderIntentHandler.validateIntent(intent)
        if (params != null) {
            readerLaunchParamsFlow.value = params
        }
    }

    /** Keycodes whose ACTION_DOWN a reader consumed — see [handleReaderKeyEvent]. */
    private val consumedKeyDowns = mutableSetOf<Int>()

    // Səhifələmə düymələri `onKeyDown`-da YOX, burada tutulur: `onKeyDown` view iyerarxiyasından
    // *sonra* çağırılır, Compose isə PAGE_UP/PAGE_DOWN-u özü udur (fokus keçidi + sürüşən
    // konteynerlərin klaviatura dəstəyi). Ölçdüm: açılışdan sonra ilk basış sadəcə fokusu geri
    // düyməsinə aparır («Geri get» tooltip-i çıxır) və oxucu heç nə etmir; sonrakı basışlar fokusun
    // harada olmasından asılı olaraq gah çatır, gah yox. S Pen düyməsi məhz bu keycode-ları
    // göndərir (`res/xml/spen_remote_action.xml`), ona görə tutuş iyerarxiyadan əvvələ çıxarıldı.
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (handleReaderKeyEvent(event)) return true
        return super.dispatchKeyEvent(event)
    }

    /**
     * Hədis oxucusu birinci yoxlanılır — eyni anda yalnız birinin `isReadingActive`-i doğru olur,
     * ona görə sıra münaqişə yaratmır.
     *
     * ACTION_UP da udulur: pəncərə səs düyməsinin buraxılışına da reaksiya verir, yəni yalnız
     * ACTION_DOWN-u udmaq sistem səs panelini çevirdiyimiz səhifənin üstündə açırdı. Buraxılış
     * yenidən naviqasiya etmir — sadəcə udulur.
     */
    private fun handleReaderKeyEvent(event: KeyEvent): Boolean = when (event.action) {
        KeyEvent.ACTION_DOWN ->
            if (hadithVm.handleKeyEvent(event.keyCode) || readerVm.handleKeyEvent(event.keyCode)) {
                consumedKeyDowns.add(event.keyCode)
                true
            } else {
                false
            }

        KeyEvent.ACTION_UP -> consumedKeyDowns.remove(event.keyCode)

        else -> false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 12+ Splash Screen API
        installSplashScreen()
        
        super.onCreate(savedInstanceState)

        // Closed APK build: `RetiredApk` has already sent the user to its own screen.
        if (isFinishing) return

        // Critical Update Check
        if (UpdateManager.getInstance(this).check4CriticalUpdate()) {
            return
        }

        // Onboarding Check — driven by the shared gate, which stores *which version* of onboarding
        // the user finished, so a release can demand it again. The legacy `SPAppActions` flag is
        // still honoured for installs that predate the shared preference.
        val completedVersion = AppPreferences.getOnboardingCompletedVersion()
        if (OnboardingGate.shouldShow(completedVersion) || SPAppActions.getRequireOnboarding(this)) {
            startActivity(Intent(this, ActivityOnboarding::class.java))
            finish()
            return
        }

        // System UI configuration
        enableEdgeToEdge()

        // Background Actions
        initBackgroundActions()

        handleIntent(intent)

        languageTagAtCreate = SPAppConfigs.getLocale(this)

        setContent {
            val appLocale by appLocaleFlow.collectAsState()

            // API 33+ recreates us itself when `LocaleManager.applicationLocales` changes. Below
            // that, `attachBaseContext` above only reads the stored language once per instance, so
            // without this the picker would leave the whole app in the previous language until the
            // next cold start.
            LaunchedEffect(appLocale.rawLanguageTag) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
                    appLocale.rawLanguageTag != languageTagAtCreate
                ) {
                    recreate()
                }
            }

            CompositionLocalProvider(LocalAppLocale provides appLocale) {
                QuranAppTheme {
                    // The greeting overlays the app rather than gating it: MainScreen composes and
                    // loads underneath while it plays, so it costs no startup time.
                    Box(Modifier.fillMaxSize()) {
                        MainScreen(readerLaunchParamsFlow)

                        // Dərin link kökdədir — bax `DuaDeepLinkHost`.
                        DuaDeepLinkHost()

                        GreetingSplash()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateAllVotdWidgets(this)
    }

    private fun initBackgroundActions() {
        scheduleActions(this)
        checkForCrashLogs(this)
    }
}
