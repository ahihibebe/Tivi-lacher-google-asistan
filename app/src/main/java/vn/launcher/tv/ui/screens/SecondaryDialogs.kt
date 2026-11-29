package vn.launcher.tv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.launcher.tv.data.CrashGuard
import vn.launcher.tv.model.ActiveDialog
import vn.launcher.tv.model.LauncherUiState
import vn.launcher.tv.model.PriceKind
import vn.launcher.tv.ui.components.MacActionButton
import vn.launcher.tv.ui.components.MacEditDialog
import vn.launcher.tv.ui.components.MacRow
import vn.launcher.tv.ui.components.MacWindowDialog
import vn.launcher.tv.ui.components.tvDialogClickable
import vn.launcher.tv.ui.theme.LauncherColors
import vn.launcher.tv.viewmodel.LauncherViewModel

@Composable
fun SecondaryDialogHost(
    dialog: ActiveDialog,
    state: LauncherUiState,
    vm: LauncherViewModel
) {
    val en = state.isEnglish
    val palette = LauncherColors.SettingsPalette

    when (dialog) {
        ActiveDialog.TvFrameMenu -> {
            MacWindowDialog(
                title = if (en) "Channels in the TV frame" else "Kênh trong khung TV",
                theme = state.theme,
                maxWidth = 520.dp,
                onDismiss = vm::closeDialog
            ) {
                state.tvChannels.forEach { ch ->
                    MacRow(
                        title = "${if (en) "Channel" else "Kênh"} ${ch.slot + 1}: ${ch.name}",
                        theme = state.theme,
                        icon = Icons.Filled.LiveTv,
                        iconTintBg = palette[5 + ch.slot],
                        showChevron = true,
                        onFocused = vm::playMove,
                        onClick = { vm.openDialog(ActiveDialog.EditChannel(ch.slot, ch.name, ch.link)) }
                    )
                }
            }
        }

        is ActiveDialog.EditChannel -> MacEditDialog(
            title = "${if (en) "Edit channel " else "Sửa kênh "}${dialog.slot + 1}",
            message = null,
            hints = listOf(
                if (en) "Channel name" else "Tên kênh",
                if (en) "Channel link" else "Liên kết mở kênh"
            ),
            initialValues = listOf(dialog.name, dialog.link),
            theme = state.theme,
            isEnglish = en,
            onSave = { vals -> vm.saveChannelSlot(dialog.slot, vals[0], vals[1]) },
            onDefault = { vm.resetChannelSlot(dialog.slot) },
            onDismiss = vm::closeDialog
        )

        ActiveDialog.VoiceChannelsEdit -> MacEditDialog(
            title = if (en) "Voice channels" else "Kênh gọi bằng giọng nói",
            message = if (en) {
                "Each channel as NAME|link, separated by commas. Say \"VTV1\", \"Open VTV3 on VieON\" or \"VTV1 on VTVgo\"."
            } else {
                "Mỗi kênh dạng TÊN|liên kết, cách nhau bằng dấu phẩy. Nói \"VTV1\", \"Mở VTV3 trên VieON\" hoặc \"VTV1 trên VTVgo\"."
            },
            hints = listOf("FPT Play", "VTVgo", "VieON"),
            initialValues = listOf(state.voiceChannelFpt, state.voiceChannelVtvgo, state.voiceChannelVieon),
            theme = state.theme,
            isEnglish = en,
            onSave = { vals -> vm.saveVoiceChannels(vals[0], vals[1], vals[2]) },
            onDefault = vm::resetVoiceChannels,
            onDismiss = vm::closeDialog
        )

        ActiveDialog.KeyMapMenu -> {
            MacWindowDialog(
                title = if (en) "Remote key shortcuts" else "Gán phím trên điều khiển",
                theme = state.theme,
                maxWidth = 540.dp,
                onDismiss = vm::closeDialog
            ) {
                state.keyShortcuts.entries.forEachIndexed { idx, (code, pkg) ->
                    val kName = vm.keyName(code)
                    val aLabel = vm.appLabelOf(pkg)
                    val isVoiceShortcut = pkg == "@voice" || pkg == "@assistant"
                    MacRow(
                        title = "$kName  →  $aLabel",
                        theme = state.theme,
                        icon = if (isVoiceShortcut) Icons.Filled.Mic else Icons.Filled.SettingsRemote,
                        iconTintBg = palette[idx % palette.size],
                        onFocused = vm::playMove,
                        onClick = { vm.openDialog(ActiveDialog.ConfirmRemoveKey(code, kName, aLabel)) }
                    )
                }
                MacRow(
                    title = if (en) "+ Shortcut: Voice Assistant (commands & AI)" else "+ Gán phím gọi Trợ lý giọng nói (AI & lệnh)",
                    theme = state.theme,
                    icon = Icons.Filled.Mic,
                    iconTintBg = palette[0],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(ActiveDialog.CaptureKey("@voice", vm.appLabelOf("@voice")))
                    }
                )
                MacRow(
                    title = if (en) "+ Shortcut: Google Assistant (system)" else "+ Gán phím gọi Google Assistant",
                    theme = state.theme,
                    icon = Icons.Filled.AutoAwesome,
                    iconTintBg = palette[3],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(ActiveDialog.CaptureKey("@assistant", vm.appLabelOf("@assistant")))
                    }
                )
                MacRow(
                    title = if (en) "+ Add app shortcut" else "+ Gán phím mở ứng dụng",
                    theme = state.theme,
                    icon = Icons.Filled.Tune,
                    iconTintBg = palette[1],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = { vm.openDialog(ActiveDialog.PickAppForKey) }
                )
            }
        }

        ActiveDialog.PickAppForKey -> {
            MacWindowDialog(
                title = if (en) "Choose target" else "Chọn mục cần gán phím",
                theme = state.theme,
                maxWidth = 540.dp,
                onDismiss = vm::closeDialog
            ) {
                MacRow(
                    title = if (en) "Voice Assistant (commands & Google AI)" else "Trợ lý giọng nói (nói lệnh & Google AI)",
                    theme = state.theme,
                    icon = Icons.Filled.Mic,
                    iconTintBg = palette[0],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(ActiveDialog.CaptureKey("@voice", vm.appLabelOf("@voice")))
                    }
                )
                MacRow(
                    title = "Google Assistant",
                    theme = state.theme,
                    icon = Icons.Filled.AutoAwesome,
                    iconTintBg = palette[3],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(ActiveDialog.CaptureKey("@assistant", vm.appLabelOf("@assistant")))
                    }
                )
                state.allApps.filter { !it.isSelf }.forEachIndexed { idx, app ->
                    MacRow(
                        title = app.label,
                        theme = state.theme,
                        icon = Icons.Filled.Apps,
                        iconTintBg = palette[(idx + 1) % palette.size],
                        onFocused = vm::playMove,
                        onClick = { vm.openDialog(ActiveDialog.CaptureKey(app.pkg, app.label)) }
                    )
                }
            }
        }

        is ActiveDialog.CaptureKey -> {
            val captureFocus = remember { FocusRequester() }
            LaunchedEffect(dialog.pkg) {
                try {
                    captureFocus.requestFocus()
                } catch (_: Exception) {
                }
            }
            MacWindowDialog(
                title = if (en) "Assign remote key" else "Gán phím điều khiển",
                theme = state.theme,
                maxWidth = 520.dp,
                onDismiss = vm::closeDialog
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1EFFFFFF))
                        .border(1.dp, LauncherColors.accent(state.theme), RoundedCornerShape(12.dp))
                        .focusRequester(captureFocus)
                        .focusable()
                        .onPreviewKeyEvent { ev ->
                            if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            if (ev.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent true
                            if (ev.key == Key.Back || ev.key == Key.Escape) {
                                vm.closeDialog()
                                return@onPreviewKeyEvent true
                            }
                            vm.assignKeyShortcut(ev.nativeKeyEvent.keyCode, dialog.pkg, dialog.label)
                            true
                        }
                        .padding(14.dp)
                ) {
                    Text(
                        text = (if (en) "Press any remote key (not D-pad/Back) to trigger:\n" else "Bấm một phím bất kỳ trên điều khiển để gọi:\n") +
                            dialog.label +
                            (if (en) "\n\n(Press Back to cancel)" else "\n\n(Bấm Back để hủy)"),
                        color = Color(0xF0FFFFFF),
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(
                        text = if (en) "Cancel" else "Hủy",
                        color = Color(0x33FFFFFF),
                        onClick = vm::closeDialog
                    )
                }
            }
        }

        is ActiveDialog.ConfirmRemoveKey -> {
            MacWindowDialog(
                title = "${if (en) "Remove shortcut " else "Xóa gán phím "}${dialog.keyName}?",
                theme = state.theme,
                maxWidth = 500.dp,
                onDismiss = vm::closeDialog
            ) {
                Text(dialog.appLabel, color = Color(0xE6FFFFFF), fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(if (en) "Cancel" else "Hủy", Color(0x33FFFFFF), onClick = vm::closeDialog)
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(
                        if (en) "Remove" else "Xóa",
                        Color(0xFFFF453A),
                        onClick = { vm.removeKeyShortcut(dialog.keyCode) }
                    )
                }
            }
        }

        ActiveDialog.FptLinkEdit -> MacEditDialog(
            title = if (en) "FPT Play – TV section link" else "FPT Play – liên kết mở Truyền hình",
            message = if (en) {
                "Used when opening FPT Play (app tile and key shortcut). Empty = open FPT Play normally."
            } else {
                "Dùng khi mở FPT Play (ô ứng dụng và phím gán). Để trống = mở FPT Play như bình thường."
            },
            hints = listOf(if (en) "Link" else "Liên kết"),
            initialValues = listOf(state.fptLink),
            theme = state.theme,
            isEnglish = en,
            onSave = { vals -> vm.saveFptLink(vals[0]) },
            onDefault = vm::resetFptLink,
            onDismiss = vm::closeDialog
        )

        ActiveDialog.PriceMenu -> {
            MacWindowDialog(
                title = if (en) "Prices" else "Bảng giá",
                theme = state.theme,
                maxWidth = 520.dp,
                onDismiss = vm::closeDialog
            ) {
                val items = listOf(
                    PriceKind.GOLD to if (en) "Gold & gold ring price" else "Giá vàng & vàng nhẫn",
                    PriceKind.COFFEE to if (en) "Domestic coffee price (giacaphe.com)" else "Giá cà phê nội địa (giacaphe.com)",
                    PriceKind.PEPPER to if (en) "Pepper price (giacaphe.com)" else "Giá hồ tiêu (giacaphe.com)",
                    PriceKind.FUEL to if (en) "Fuel price (zones 1 and 2)" else "Giá xăng dầu (vùng 1, vùng 2)"
                )
                items.forEachIndexed { idx, (kind, label) ->
                    MacRow(
                        title = label,
                        theme = state.theme,
                        icon = Icons.Filled.Payments,
                        iconTintBg = palette[idx],
                        showChevron = true,
                        onFocused = vm::playMove,
                        onClick = { vm.openPrice(kind) }
                    )
                }
                MacRow(
                    title = if (en) "Edit price sources…" else "Sửa nguồn bảng giá…",
                    theme = state.theme,
                    icon = Icons.Filled.Tune,
                    iconTintBg = palette[4],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = { vm.openDialog(ActiveDialog.EditPriceUrls) }
                )
            }
        }

        ActiveDialog.EditPriceUrls -> MacEditDialog(
            title = if (en) "Price sources" else "Nguồn bảng giá",
            message = if (en) {
                "Web page addresses that show the price tables. Change them if a default page shows no table."
            } else {
                "Địa chỉ trang web hiển thị bảng giá. Đổi sang trang khác nếu trang mặc định không hiện bảng."
            },
            hints = listOf(
                if (en) "Gold" else "Giá vàng",
                if (en) "Coffee" else "Giá cà phê",
                if (en) "Pepper" else "Giá hồ tiêu",
                if (en) "Fuel" else "Giá xăng dầu"
            ),
            initialValues = listOf(
                state.priceUrls[PriceKind.GOLD].orEmpty(),
                state.priceUrls[PriceKind.COFFEE].orEmpty(),
                state.priceUrls[PriceKind.PEPPER].orEmpty(),
                state.priceUrls[PriceKind.FUEL].orEmpty()
            ),
            theme = state.theme,
            isEnglish = en,
            onSave = { v -> vm.savePriceUrls(v[0], v[1], v[2], v[3]) },
            onDefault = vm::resetPriceUrls,
            onDismiss = vm::closeDialog
        )

        is ActiveDialog.PriceViewer -> PriceViewerDialog(dialog, state, vm)

        is ActiveDialog.VoiceListening -> VoiceListeningDialog(dialog, state, vm)

        is ActiveDialog.TimeBoard -> TimeBoardDialog(dialog, state, vm)

        is ActiveDialog.WeatherBoard -> WeatherBoardDialog(dialog, state, vm)

        is ActiveDialog.AiAnswerBoard -> AiAnswerBoardDialog(dialog, state, vm)

        is ActiveDialog.AppCheckConfig -> AppCheckConfigDialog(dialog, state, vm)

        ActiveDialog.MediaSettings -> {
            MacWindowDialog(
                title = if (en) "Music & photos" else "Nhạc & ảnh",
                theme = state.theme,
                maxWidth = 520.dp,
                onDismiss = vm::closeDialog
            ) {
                MacRow(
                    title = if (en) "Choose slideshow folders…" else "Chọn thư mục ảnh trình chiếu…",
                    theme = state.theme,
                    icon = Icons.Filled.Image,
                    iconTintBg = palette[2],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = { vm.chooseSlideFolders() }
                )
                MacRow(
                    title = "${if (en) "Seconds per photo: " else "Thời gian chuyển ảnh: "}${state.slideSeconds}s",
                    theme = state.theme,
                    icon = Icons.Filled.Tune,
                    iconTintBg = palette[3],
                    showChevron = true,
                    onFocused = vm::playMove,
                    onClick = { vm.openDialog(ActiveDialog.ChooseSlideSeconds) }
                )
                MacRow(
                    title = if (en) "Refresh music & photo library" else "Làm mới thư viện nhạc & ảnh",
                    theme = state.theme,
                    icon = Icons.Filled.MusicNote,
                    iconTintBg = palette[8],
                    onFocused = vm::playMove,
                    onClick = { vm.refreshAllMediaLibrary() }
                )
            }
        }

        ActiveDialog.ChooseSlideSeconds -> {
            val opts = listOf(3, 5, 8, 15, 30)
            MacWindowDialog(
                title = if (en) "Seconds per photo" else "Thời gian chuyển ảnh",
                theme = state.theme,
                maxWidth = 440.dp,
                onDismiss = vm::closeDialog
            ) {
                opts.forEachIndexed { idx, sec ->
                    MacRow(
                        title = "$sec${if (en) " seconds" else " giây"}",
                        theme = state.theme,
                        icon = Icons.Filled.Tune,
                        iconTintBg = palette[idx % palette.size],
                        trailing = if (sec == state.slideSeconds) "✓" else null,
                        onFocused = vm::playMove,
                        onClick = {
                            vm.playSelect()
                            vm.setSlideSeconds(sec)
                        }
                    )
                }
            }
        }

        is ActiveDialog.ChooseSlideFolders -> {
            val selected = remember(dialog) {
                mutableStateListOf<String>().apply { addAll(dialog.selectedIds) }
            }
            MacWindowDialog(
                title = if (en) "Slideshow folders (storage, USB)" else "Thư mục ảnh trình chiếu (bộ nhớ, USB)",
                theme = state.theme,
                maxWidth = 540.dp,
                onDismiss = vm::closeDialog
            ) {
                dialog.albums.forEach { album ->
                    val checked = selected.contains(album.id)
                    var rowFocused by remember { mutableStateOf(false) }
                    val rowInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (rowFocused) LauncherColors.accent(state.theme).copy(alpha = 0.65f) else Color.Transparent)
                            .border(
                                width = if (rowFocused) 1.dp else 0.dp,
                                color = if (rowFocused) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .tvDialogClickable(
                                interactionSource = rowInteraction,
                                onFocusStateChanged = { rowFocused = it },
                                onClick = {
                                    if (checked) selected.remove(album.id) else selected.add(album.id)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = LauncherColors.accent(state.theme),
                                uncheckedColor = Color(0x99FFFFFF),
                                checkmarkColor = Color.White
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${album.name} (${album.count})", color = Color.White, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(
                        text = if (en) "All photos" else "Tất cả ảnh",
                        color = Color(0x33FFFFFF),
                        onClick = { vm.saveSlideFolders(null) }
                    )
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(
                        text = if (en) "Cancel" else "Hủy",
                        color = Color(0x33FFFFFF),
                        onClick = vm::closeDialog
                    )
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(
                        text = if (en) "Save" else "Lưu",
                        color = LauncherColors.accent(state.theme),
                        onClick = { vm.saveSlideFolders(selected.toSet()) }
                    )
                }
            }
        }

        ActiveDialog.DefaultLauncherMenu -> {
            val ip = state.localIp ?: "<IP-TV>"
            val pkg = LocalContext.current.packageName
            val setCmd = "adb shell cmd package set-home-activity $pkg/vn.launcher.tv.MainActivity"
            MacWindowDialog(
                title = if (en) "Set as default launcher" else "Đặt launcher mặc định",
                theme = state.theme,
                maxWidth = 540.dp,
                onDismiss = vm::closeDialog
            ) {
                MacRow(
                    title = if (en) "System dialog" else "Hộp thoại hệ thống",
                    theme = state.theme,
                    icon = Icons.Filled.Home,
                    iconTintBg = palette[1],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.closeDialog()
                        vm.requestSystemDefaultLauncher()
                    }
                )
                MacRow(
                    title = if (en) "ADB over Wi-Fi" else "ADB qua Wi-Fi",
                    theme = state.theme,
                    icon = Icons.Filled.SettingsRemote,
                    iconTintBg = palette[2],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(
                            ActiveDialog.AdbHelp(
                                title = if (en) "ADB over Wi-Fi" else "ADB qua Wi-Fi",
                                intro = if (en) {
                                    "1. On the TV: Settings → Developer options → enable USB debugging and network debugging.\n" +
                                        "2. On your computer, run the commands below. Accept the debugging prompt on the TV if it appears."
                                } else {
                                    "1. Trên TV: Cài đặt → Tùy chọn nhà phát triển → bật Gỡ lỗi USB và Gỡ lỗi qua mạng.\n" +
                                        "2. Trên máy tính, chạy các lệnh dưới đây. Nếu TV hỏi cho phép gỡ lỗi thì chọn Cho phép."
                                },
                                command = "adb connect $ip:5555\n$setCmd"
                            )
                        )
                    }
                )
                MacRow(
                    title = if (en) "ADB over USB" else "ADB qua USB",
                    theme = state.theme,
                    icon = Icons.Filled.SettingsRemote,
                    iconTintBg = palette[3],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(
                            ActiveDialog.AdbHelp(
                                title = if (en) "ADB over USB" else "ADB qua USB",
                                intro = if (en) {
                                    "1. Enable USB debugging on the TV and connect it to the computer with a USB cable.\n" +
                                        "2. Run the commands below. Accept the debugging prompt on the TV if it appears."
                                } else {
                                    "1. Bật Gỡ lỗi USB trên TV và nối TV với máy tính bằng cáp USB (cổng hỗ trợ ADB).\n" +
                                        "2. Chạy các lệnh dưới đây trên máy tính. Nếu TV hỏi cho phép gỡ lỗi thì chọn Cho phép."
                                },
                                command = "adb devices\n$setCmd"
                            )
                        )
                    }
                )
                MacRow(
                    title = if (en) "Automatic (local ADB)" else "Tự động bằng ADB nội bộ",
                    theme = state.theme,
                    icon = Icons.Filled.Tune,
                    iconTintBg = palette[4],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.closeDialog()
                        vm.autoSetDefaultLauncher()
                    }
                )
                MacRow(
                    title = if (en) "How to enable network ADB" else "Hướng dẫn bật ADB qua mạng",
                    theme = state.theme,
                    icon = Icons.Filled.Tune,
                    iconTintBg = palette[6],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(
                            ActiveDialog.AdbHelp(
                                title = if (en) "Enable network ADB" else "Bật ADB qua mạng",
                                intro = if (en) {
                                    "\"Automatic with local ADB\" lets the launcher connect to the TV's own ADB (port 5555).\n\n" +
                                        "1. On the TV: Settings → Developer options → enable USB debugging and network debugging (if available).\n" +
                                        "2. If port 5555 is not available (Android 11+), connect a computer and run the command below once (it resets on reboot).\n" +
                                        "3. Choose Always allow when the TV asks."
                                } else {
                                    "Tính năng \"Tự động bằng ADB nội bộ\" cho launcher tự kết nối tới ADB của chính TV (cổng 5555).\n\n" +
                                        "1. Trên TV: Cài đặt → Tùy chọn nhà phát triển → bật Gỡ lỗi USB và Gỡ lỗi qua mạng (nếu có).\n" +
                                        "2. Nếu TV không có cổng 5555 (Android 11 trở lên), kết nối máy tính với TV rồi chạy lệnh dưới đây một lần.\n" +
                                        "3. Khi TV hỏi cho phép gỡ lỗi, chọn Luôn cho phép."
                                },
                                command = "adb tcpip 5555"
                            )
                        )
                    }
                )
                MacRow(
                    title = if (en) "Restore stock launcher" else "Khôi phục launcher gốc",
                    theme = state.theme,
                    icon = Icons.Filled.Home,
                    iconTintBg = palette[5],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.openDialog(
                            ActiveDialog.AdbHelp(
                                title = if (en) "Restore stock launcher" else "Khôi phục launcher gốc",
                                intro = if (en) {
                                    "Use this if the screen is black or you want the old home screen back. Pick the command matching Android TV or Google TV."
                                } else {
                                    "Dùng khi màn hình đen hoặc muốn quay về giao diện cũ. Chọn 1 trong 2 lệnh phù hợp với Android TV hoặc Google TV."
                                },
                                command = "adb shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity\n" +
                                    "adb shell cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.HomeActivity"
                            )
                        )
                    }
                )
            }
        }

        is ActiveDialog.AdbHelp -> {
            MacWindowDialog(title = dialog.title, theme = state.theme, maxWidth = 560.dp, onDismiss = vm::closeDialog) {
                Text(dialog.intro, color = Color(0xE6FFFFFF), fontSize = 13.sp, modifier = Modifier.padding(6.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = dialog.command,
                    color = Color(0xFF64D2FF),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x40000000))
                        .padding(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(if (en) "Close" else "Đóng", Color(0x33FFFFFF), onClick = vm::closeDialog)
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(
                        text = if (en) "Copy commands" else "Sao chép lệnh",
                        color = LauncherColors.accent(state.theme),
                        onClick = {
                            vm.copyToClipboard("adb", dialog.command)
                            vm.closeDialog()
                        }
                    )
                }
            }
        }

        ActiveDialog.HiddenAppsMenu -> {
            val hidden = state.hiddenPackages.sorted()
            MacWindowDialog(
                title = if (en) "Hidden apps" else "Ứng dụng đã ẩn",
                theme = state.theme,
                maxWidth = 520.dp,
                onDismiss = vm::closeDialog
            ) {
                if (hidden.isEmpty()) {
                    Text(
                        text = if (en) "No hidden apps" else "Chưa có ứng dụng nào bị ẩn",
                        color = Color(0xCCFFFFFF),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    hidden.forEachIndexed { idx, pkg ->
                        MacRow(
                            title = vm.appLabelOf(pkg),
                            theme = state.theme,
                            icon = Icons.Filled.Apps,
                            iconTintBg = palette[idx % palette.size],
                            onFocused = vm::playMove,
                            onClick = {
                                vm.playSelect()
                                vm.restoreHiddenApp(pkg)
                            }
                        )
                    }
                }
            }
        }

        ActiveDialog.MusicPanel -> MusicPanelDialog(
            music = state.music,
            theme = state.theme,
            isEnglish = en,
            onPrev = vm::prevTrack,
            onTogglePlay = vm::toggleMusicPlay,
            onStop = vm::stopMusicPlayback,
            onNext = vm::nextTrack,
            onSelectTrack = vm::playTrack,
            onRefresh = vm::refreshMusicLibrary,
            onDismiss = vm::closeDialog
        )

        ActiveDialog.ConfirmStandby -> {
            MacWindowDialog(
                title = if (en) "Enter standby mode?" else "Bật chế độ chờ?",
                theme = state.theme,
                maxWidth = 500.dp,
                onDismiss = vm::closeDialog
            ) {
                Text(
                    text = if (en) "The TV will switch to standby (sleep) mode. Local ADB must be enabled."
                    else "TV sẽ chuyển sang chế độ chờ (tạm nghỉ màn hình). Cần bật ADB nội bộ.",
                    color = Color(0xE6FFFFFF),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(8.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(if (en) "Cancel" else "Hủy", Color(0x33FFFFFF), onClick = vm::closeDialog)
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(if (en) "Standby" else "Chế độ chờ", Color(0xFF5E5CE6), onClick = vm::enterStandby)
                }
            }
        }

        is ActiveDialog.TileActions -> {
            MacWindowDialog(title = dialog.app.label, theme = state.theme, maxWidth = 460.dp, onDismiss = vm::closeDialog) {
                MacRow(
                    title = if (en) "Move" else "Di chuyển",
                    theme = state.theme,
                    icon = Icons.AutoMirrored.Filled.DriveFileMove,
                    iconTintBg = palette[0],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.playSelect()
                        vm.startMove(dialog.app)
                    }
                )
                MacRow(
                    title = if (en) "Hide" else "Ẩn",
                    theme = state.theme,
                    icon = Icons.Filled.VisibilityOff,
                    iconTintBg = palette[1],
                    onFocused = vm::playMove,
                    onClick = {
                        vm.playSelect()
                        vm.hideApp(dialog.app)
                    }
                )
                if (!dialog.app.isSelf) {
                    MacRow(
                        title = if (en) "Uninstall" else "Xóa",
                        theme = state.theme,
                        icon = Icons.Filled.Delete,
                        iconTintBg = palette[5],
                        onFocused = vm::playMove,
                        onClick = {
                            vm.playSelect()
                            vm.uninstallApp(dialog.app)
                        }
                    )
                }
            }
        }

        is ActiveDialog.PersonalAiKeyConfig -> PersonalAiKeyDialog(dialog, state, vm)

        is ActiveDialog.SpeechPopup -> {
            MacWindowDialog(title = dialog.title, theme = state.theme, maxWidth = 520.dp, onDismiss = vm::closeDialog) {
                Text(dialog.message, color = Color(0xE6FFFFFF), fontSize = 14.sp, modifier = Modifier.padding(8.dp))
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(if (en) "Close" else "Đóng", LauncherColors.accent(state.theme), onClick = vm::closeDialog)
                }
            }
        }

        is ActiveDialog.CrashReport -> {
            MacWindowDialog(
                title = if (en) "The launcher hit an error earlier" else "Launcher từng gặp lỗi",
                theme = state.theme,
                maxWidth = 560.dp,
                onDismiss = vm::closeDialog
            ) {
                Text(
                    text = CrashGuard.firstLines(dialog.trace, 10),
                    color = Color(0xCCFFFFFF),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(6.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    MacActionButton(if (en) "Close" else "Đóng", Color(0x33FFFFFF), onClick = vm::closeDialog)
                    Spacer(Modifier.width(10.dp))
                    MacActionButton(
                        text = if (en) "Copy" else "Sao chép",
                        color = LauncherColors.accent(state.theme),
                        onClick = {
                            vm.copyToClipboard("crash", dialog.trace)
                            vm.closeDialog()
                        }
                    )
                }
            }
        }

        else -> Unit
    }
}
