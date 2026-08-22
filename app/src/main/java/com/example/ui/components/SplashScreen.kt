package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAppStrings
import kotlinx.coroutines.delay
import java.util.Calendar

data class SplashDailyContent(
    val ayahArabic: String,
    val ayahMeaningTr: String,
    val ayahSurahTr: String,
    val ayahMeaningEn: String,
    val ayahSurahEn: String,
    val hadithArabic: String,
    val hadithMeaningTr: String,
    val hadithSourceTr: String,
    val hadithMeaningEn: String,
    val hadithSourceEn: String
)

private val splashContentsList = listOf(
    SplashDailyContent(
        ayahArabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
        ayahMeaningTr = "«Bilesiniz ki, kalpler ancak Allah'ı anmakla (zikirle) huzur bulur.»",
        ayahSurahTr = "Ra'd Sûresi, 28. Âyet",
        ayahMeaningEn = "“Verily, in the remembrance of Allah do hearts find rest.”",
        ayahSurahEn = "Surah Ar-Ra'd, Verse 28",
        hadithArabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
        hadithMeaningTr = "«Ameller ancak niyetlere göredir. Herkes için niyet ettiği ne ise yalnızca o vardır.»",
        hadithSourceTr = "Buhârî, Bed'ü'l-Vahy 1; Müslim, İmâre 155",
        hadithMeaningEn = "“Verily, actions are judged by intentions, and everyone will get what they intended.”",
        hadithSourceEn = "Sahih al-Bukhari & Sahih Muslim"
    ),
    SplashDailyContent(
        ayahArabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ٭ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
        ayahMeaningTr = "«Şüphesiz her zorlukla beraber bir kolaylık vardır. Muhakkak her güçlükle bir ferahlık vardır.»",
        ayahSurahTr = "İnşirâh Sûresi, 5-6. Âyet",
        ayahMeaningEn = "“Verily, along with every hardship is relief, verily, along with every hardship is relief.”",
        ayahSurahEn = "Surah Ash-Sharh, Verses 5-6",
        hadithArabic = "يَسِّرُوا وَلاَ تُعَسِّرُوا، وَبَشِّرُوا وَلاَ تُنَفِّرُوا",
        hadithMeaningTr = "«Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.»",
        hadithSourceTr = "Buhârî, İlim 11; Müslim, Cihâd 6",
        hadithMeaningEn = "“Facilitate things to people, and do not make things difficult, give glad tidings and do not drive them away.”",
        hadithSourceEn = "Sahih al-Bukhari & Sahih Muslim"
    ),
    SplashDailyContent(
        ayahArabic = "وَقَالَ رَبُّكُمُ ادْعُونِي أَسْتَجِبْ لَكُمْ",
        ayahMeaningTr = "«Rabbiniz buyurdu ki: Bana dua edin, size icabet edip duanızı kabul edeyim.»",
        ayahSurahTr = "Mü'min Sûresi, 60. Âyet",
        ayahMeaningEn = "“And your Lord said: 'Call upon Me, I will respond to you.'”",
        ayahSurahEn = "Surah Ghafir, Verse 60",
        hadithArabic = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
        hadithMeaningTr = "«Dua ibadetin ta kendisidir (özüdür).»",
        hadithSourceTr = "Tirmizî, Deavât 1; Ebû Dâvûd, Vitr 23",
        hadithMeaningEn = "“Supplication is worship itself.”",
        hadithSourceEn = "Sunan At-Tirmidhi & Abu Dawud"
    ),
    SplashDailyContent(
        ayahArabic = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
        ayahMeaningTr = "«Sabır ve namaz ile Allah'tan yardım isteyin.»",
        ayahSurahTr = "Bakara Sûresi, 45. Âyet",
        ayahMeaningEn = "“And seek help through patience and prayer.”",
        ayahSurahEn = "Surah Al-Baqarah, Verse 45",
        hadithArabic = "الصَّلاَةُ عِمَادُ الدِّينِ",
        hadithMeaningTr = "«Namaz dinin direğidir; onu dosdoğru kılan dinini ikame etmiş olur.»",
        hadithSourceTr = "Beyhakî, Şuabü'l-Îmân",
        hadithMeaningEn = "“Prayer is the pillar of religion; whoever establishes it has established the religion.”",
        hadithSourceEn = "Bayhaqi"
    ),
    SplashDailyContent(
        ayahArabic = "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
        ayahMeaningTr = "«Şüphesiz Allah, sabredenlerle beraberdir.»",
        ayahSurahTr = "Bakara Sûresi, 153. Âyet",
        ayahMeaningEn = "“Verily, Allah is with those who are patient.”",
        ayahSurahEn = "Surah Al-Baqarah, Verse 153",
        hadithArabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
        hadithMeaningTr = "«Sizin en hayırlınız, Kur'an'ı öğrenen ve başkalarına öğreteninizdir.»",
        hadithSourceTr = "Buhârî, Fezâilü'l-Kur'ân 21",
        hadithMeaningEn = "“The best among you are those who learn the Quran and teach it.”",
        hadithSourceEn = "Sahih al-Bukhari"
    )
)

@Composable
fun AppSplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.splashVerseTitle == "VERSE OF THE DAY"

    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val content = remember(dayOfYear) { splashContentsList[dayOfYear % splashContentsList.size] }

    val ayahMeaning = if (isEnglish) content.ayahMeaningEn else content.ayahMeaningTr
    val ayahSurah = if (isEnglish) content.ayahSurahEn else content.ayahSurahTr
    val hadithMeaning = if (isEnglish) content.hadithMeaningEn else content.hadithMeaningTr
    val hadithSource = if (isEnglish) content.hadithSourceEn else content.hadithSourceTr

    var startAnimation by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableIntStateOf(10) }
    val totalSeconds = 10

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "splashAlpha"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splashScale"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        while (secondsRemaining > 0) {
            delay(1000)
            secondsRemaining -= 1
        }
        onSplashFinished()
    }

    val progress = (totalSeconds - secondsRemaining).toFloat() / totalSeconds.toFloat()
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF012019),
                        Color(0xFF064E3B),
                        Color(0xFF047857),
                        Color(0xFF022C22)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .alpha(alphaAnim)
                .scale(scaleAnim),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Basmala
            Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.95f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Logo & Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_app_logo),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = strings.appTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = strings.splashSubtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFCCFBF1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 1. CARD: VERSE OF THE DAY
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F3D32).copy(alpha = 0.85f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.splashVerseTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.secondary,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = content.ayahArabic,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 30.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = ayahMeaning,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE6FFFA),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = ayahSurah,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF99F6E4),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. CARD: HADITH OF THE DAY
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F3D32).copy(alpha = 0.85f)
                ),
                border = BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatQuote,
                            contentDescription = null,
                            tint = Color(0xFF2DD4BF),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.splashHadithTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF2DD4BF),
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = content.hadithArabic,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = hadithMeaning,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE6FFFA),
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = hadithSource,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF99F6E4),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Progress & Countdown
            Column(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${strings.splashOpening} (${secondsRemaining}s)",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Enter App Button
            Button(
                onClick = onSplashFinished,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color(0xFF1E293B)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = strings.splashEnterApp,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
