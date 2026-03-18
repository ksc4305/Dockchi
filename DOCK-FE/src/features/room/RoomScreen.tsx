import React from 'react';
import { Alert, ScrollView, StyleSheet, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { AppColorStyles } from '@core/theme/colors';
import { KBODiaGothicTextStyle } from '@core/theme/typography';
import { CustomAppBar } from '../../shared/components/app_bar/CustomAppBar';
import { FilledButton } from '../../shared/components/buttons/FilledButton';
import { MeetingCard } from './components/MeetingCard';
import { meetingRoomMockData } from './models/roomMockData';

export function RoomScreen() {
  const handleCreateMeetingPress = () => {
    Alert.alert('새 모임', '모임 생성 화면은 아직 연결 전입니다.');
  };

  return (
    <SafeAreaView style={styles.safeArea} edges={['top']}>
      <CustomAppBar
        title="모임방"
        centerTitle={false}
        showBackButton={false}
        showDivider
        backgroundColor={AppColorStyles.background}
        actions={[
          <FilledButton
            text="+ 새 모임"
            onPress={handleCreateMeetingPress}
            isFullWidth={false}
            width={67}
            height={24}
            borderRadius={6}
            style={styles.createButton}
            textStyle={styles.createButtonText}
          />,
        ]}
      />
      <ScrollView style={styles.container} contentContainerStyle={styles.content}>
        <View style={styles.cardList}>
          {meetingRoomMockData.map((meeting) => (
            <MeetingCard key={meeting.id} meeting={meeting} />
          ))}
        </View>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safeArea: {
    flex: 1,
    backgroundColor: AppColorStyles.background,
  },
  container: {
    flex: 1,
    backgroundColor: AppColorStyles.background,
  },
  content: {
    paddingTop: 18,
    paddingBottom: 28,
  },
  createButton: {
    paddingHorizontal: 0,
  },
  createButtonText: {
    ...KBODiaGothicTextStyle.medium({
      fontSize: 13,
      color: AppColorStyles.black,
      lineHeight: 16,
      letterSpacing: 0.5,
    }),
  },
  cardList: {
    paddingHorizontal: 21,
    gap: 22,
  },
});
