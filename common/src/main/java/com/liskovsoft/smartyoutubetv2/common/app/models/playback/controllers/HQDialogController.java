package com.liskovsoft.smartyoutubetv2.common.app.models.playback.controllers;

import com.liskovsoft.sharedutils.helpers.MessageHelpers;
import com.liskovsoft.smartyoutubetv2.common.R;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.BasePlayerController;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionCategory;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.OptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.common.exoplayer.selector.FormatItem;
import com.liskovsoft.smartyoutubetv2.common.utils.AppDialogUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HQDialogController extends BasePlayerController {
    private static final String TAG = HQDialogController.class.getSimpleName();
    private static final int VIDEO_FORMATS_ID = 132;
    private static final int AUDIO_FORMATS_ID = 133;
    private static final int SIMPLE_QUALITY_ID = 134;
    private static final int CAPTIONS_ID = 135;
    // NOTE: using map, because same item could be changed time to time
    private final Map<Integer, OptionCategory> mCategories = new LinkedHashMap<>();
    private final Map<Integer, OptionCategory> mCategoriesInt = new LinkedHashMap<>();
    private final Set<Runnable> mHideListeners = new HashSet<>();
    private AppDialogPresenter mAppDialogPresenter;

    @Override
    public void onInit() {
        mAppDialogPresenter = AppDialogPresenter.instance(getContext());
    }

    @Override
    public void onViewResumed() {
        //updateBackgroundPlayback();
    }

    @Override
    public void onButtonClicked(int buttonId, int buttonState) {
        if (buttonId == R.id.lb_control_high_quality) {
            onHighQualityClicked();
        }
    }

    private void onHighQualityClicked() {
        fitVideoIntoDialog();

        addQualityCategories();
        addCaptionsButton();
        addAudioLanguage();
        addSpeedCategory();
        addRepeatCategory();
        addPresetsCategory();
        addVideoZoomCategory();
        addNetworkEngine();
        addVideoBufferCategory();
        addAudioDelayCategory();
        addPitchEffectCategory();
        addSleepTimerCategory();
        //addBackgroundPlaybackCategory();

        appendOptions(mCategoriesInt);
        appendOptions(mCategories);
        appendOverflowButtons();

        mAppDialogPresenter.showDialog(getContext().getString(R.string.playback_settings), this::onDialogHide);
    }

    private void addCaptionsButton() {
        if (getPlayer() == null) {
            return;
        }

        FormatItem subtitle = getPlayer().getSubtitleFormat();
        CharSequence value = subtitle == null || subtitle.isDefault() || subtitle.getTitle() == null ?
                getContext().getString(R.string.option_disabled) : subtitle.getTitle();

        addCategoryInt(OptionCategory.from(
                CAPTIONS_ID,
                OptionCategory.TYPE_SINGLE_BUTTON,
                getContext().getString(R.string.subtitle_category_title),
                Collections.singletonList(UiOptionItem.from(
                        getContext().getString(R.string.subtitle_category_title),
                        value,
                        option -> getMainController().onButtonLongClicked(
                                R.id.lb_control_closed_captioning,
                                getPlayer().getButtonState(R.id.lb_control_closed_captioning))))));
    }

    /**
     * The player buttons that don't fit into the single row
     */
    private void appendOverflowButtons() {
        if (getPlayer() == null) {
            return;
        }

        for (Map.Entry<Integer, CharSequence> button : getPlayer().getOverflowButtons().entrySet()) {
            int buttonId = button.getKey();

            mAppDialogPresenter.appendSingleButton(UiOptionItem.from(button.getValue(), option -> {
                if (getPlayer() == null) {
                    return;
                }

                int state = getPlayer().getButtonState(buttonId);

                // These leave the player, so close the panel first
                if (buttonId == R.id.action_pip || buttonId == R.id.action_search) {
                    mAppDialogPresenter.closeDialog();
                }

                getMainController().onButtonClicked(buttonId, state);
            }));
        }
    }

    private void addSpeedCategory() {
        if (getPlayer() == null) {
            return;
        }
        addCategoryInt(AppDialogUtil.createSpeedListCategory(getContext(), getPlayer()));
    }

    private void addRepeatCategory() {
        addCategoryInt(AppDialogUtil.createPlaybackModeCategory(getContext(), () -> {
            if (getPlayer() != null) {
                getPlayer().setButtonState(R.id.action_repeat, getPlayerData().getPlaybackMode());
            }
        }));
    }

    private void addQualityCategories() {
        if (getPlayer() == null) {
            return;
        }

        List<FormatItem> videoFormats = getPlayer().getVideoFormats();
        List<FormatItem> audioFormats = getPlayer().getAudioFormats();
        String audioFormatsTitle = getContext().getString(R.string.title_audio_formats);

        addCategoryInt(OptionCategory.from(
                SIMPLE_QUALITY_ID,
                OptionCategory.TYPE_RADIO_LIST,
                "Quality",
                createSimpleQualityOptions(videoFormats)));
        addCategoryInt(OptionCategory.from(
                VIDEO_FORMATS_ID,
                OptionCategory.TYPE_RADIO_LIST,
                "Custom quality",
                UiOptionItem.from(videoFormats, this::selectFormatOption, getContext().getString(R.string.option_disabled))));
        addCategoryInt(OptionCategory.from(
                AUDIO_FORMATS_ID,
                OptionCategory.TYPE_RADIO_LIST,
                audioFormatsTitle,
                UiOptionItem.from(audioFormats, this::selectFormatOption, getContext().getString(R.string.option_disabled))));
    }

    /**
     * One entry per resolution. The current format wins, then SDR codecs in the order avc, vp9, av1.
     */
    private List<OptionItem> createSimpleQualityOptions(List<FormatItem> formats) {
        Map<String, FormatItem> best = new LinkedHashMap<>();

        if (formats != null) {
            for (FormatItem format : formats) {
                if (format.getTitle() == null || format.getHeight() <= 0) {
                    continue; // "Disabled" entry stays in the custom list
                }

                String label = getQualityLabel(format);
                FormatItem current = best.get(label);

                if (current == null || getQualityScore(format) > getQualityScore(current)) {
                    best.put(label, format);
                }
            }
        }

        List<OptionItem> options = new ArrayList<>();

        for (Map.Entry<String, FormatItem> entry : best.entrySet()) {
            FormatItem format = entry.getValue();
            options.add(UiOptionItem.from(entry.getKey(),
                    option -> selectFormatOption(UiOptionItem.from(format, this::selectFormatOption)), format.isSelected()));
        }

        return options;
    }

    private String getQualityLabel(FormatItem format) {
        String title = format.getTitle().toString();
        String label = title.split(",")[0].trim();

        if (format.getFrameRate() >= 48) {
            label += " 60fps";
        }

        if (title.contains("HDR")) {
            label += " HDR";
        }

        return label;
    }

    private int getQualityScore(FormatItem format) {
        if (format.isSelected()) {
            return 4;
        }

        String title = format.getTitle().toString();

        return title.contains("avc") ? 3 : title.contains("vp9") ? 2 : 1;
    }

    private void selectFormatOption(OptionItem option) {
        if (getPlayer() == null) {
            return;
        }

        FormatItem formatItem = UiOptionItem.toFormat(option);
        getPlayer().setFormat(formatItem);
        persistFormat(formatItem);

        if (getPlayerData().getFormat(formatItem.getType()).isPreset()) {
            // Preset currently active. Show warning about format reset.
            MessageHelpers.showMessage(getContext(), R.string.video_preset_enabled);
        }

        if (!getPlayer().containsMedia()) {
            getPlayer().reloadPlayback();
        }

        // Make result easily be spotted by the user
        if (formatItem.getType() == FormatItem.TYPE_VIDEO) {
            getPlayer().showOverlay(false);
        }
    }

    private void persistFormat(FormatItem formatItem) {
        if (formatItem.getType() == FormatItem.TYPE_VIDEO) {
            if (!getPlayerData().getFormat(FormatItem.TYPE_VIDEO).isPreset()) {
                getPlayerData().setFormat(formatItem);
            } else {
                getPlayerData().setTempVideoFormat(formatItem);
            }
        } else {
            getPlayerData().setFormat(formatItem);
        }
    }

    private void addVideoBufferCategory() {
        if (getPlayer() == null) {
            return;
        }
        addCategoryInt(AppDialogUtil.createVideoBufferCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addAudioDelayCategory() {
        if (getPlayer() == null) {
            return;
        }
        addCategoryInt(AppDialogUtil.createAudioDelayCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addPitchEffectCategory() {
        addCategoryInt(AppDialogUtil.createPitchEffectCategory(getContext()));
    }

    private void addSleepTimerCategory() {
        addCategoryInt(AppDialogUtil.createSleepTimerCategory(getContext()));
    }

    private void addAudioLanguage() {
        if (getPlayer() == null) {
            return;
        }
        addCategoryInt(AppDialogUtil.createAudioLanguageCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void addNetworkEngine() {
        if (getPlayer() == null) {
            return;
        }
        addCategoryInt(AppDialogUtil.createNetworkEngineCategory(getContext(),
                () -> getPlayer().restartEngine()));
    }

    private void onDialogHide() {
        //updateBackgroundPlayback();

        for (Runnable listener : mHideListeners) {
            listener.run();
        }

        mHideListeners.clear();
        mCategories.clear();
        mCategoriesInt.clear();
    }

    //private void updateBackgroundPlayback() {
    //    ViewManager.instance(getContext()).blockTop(null);
    //
    //    if (getPlayer() != null) {
    //        getPlayer().setBackgroundMode(getPlayerData().getBackgroundMode());
    //    }
    //}

    //private void addBackgroundPlaybackCategory() {
    //    OptionCategory category =
    //            AppDialogUtil.createBackgroundPlaybackCategory(getContext(), getPlayerData(), GeneralData.instance(getContext()), this::updateBackgroundPlayback);
    //
    //    addCategoryInt(category);
    //}

    private void addPresetsCategory() {
        addCategoryInt(AppDialogUtil.createVideoPresetsCategory(
                getContext(), () -> {
                    if (getPlayer() == null) {
                        return;
                    }

                    FormatItem format = getPlayerData().getFormat(FormatItem.TYPE_VIDEO);
                    getPlayer().setFormat(format);

                    if (!getPlayer().containsMedia()) {
                        getPlayer().reloadPlayback();
                    }

                    // Make result easily be spotted by the user
                    getPlayer().showOverlay(false);
                }
        ));
    }

    private void addVideoZoomCategory() {
        if (getPlayer() == null) {
            return;
        }

        addCategoryInt(AppDialogUtil.createVideoZoomCategory(
                getContext(), () -> {
                    getPlayer().setResizeMode(getPlayerData().getResizeMode());
                    getPlayer().setZoomPercents(getPlayerData().getZoomPercents());

                    // Make result easily be spotted by the user
                    getPlayer().showOverlay(false);
                }));
    }

    private void removeCategoryInt(int id) {
        mCategoriesInt.remove(id);
    }

    private void addCategoryInt(OptionCategory category) {
        mCategoriesInt.put(category.id, category);
    }

    public void removeCategory(int id) {
        mCategories.remove(id);
    }

    public void addCategory(OptionCategory category) {
        mCategories.put(category.id, category);
    }

    public void addOnDialogHide(Runnable listener) {
        mHideListeners.add(listener);
    }

    public void removeOnDialogHide(Runnable listener) {
        mHideListeners.remove(listener);
    }

    private void appendOptions(Map<Integer, OptionCategory> categories) {
        for (OptionCategory category : categories.values()) {
            mAppDialogPresenter.appendCategory(category);
        }
    }
}
