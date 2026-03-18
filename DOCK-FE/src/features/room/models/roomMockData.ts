export type MeetingRoomStatus = 'closed' | 'ready';

export interface MeetingRoom {
  id: number;
  category: string;
  title: string;
  subtitle: string;
  memberCount: number;
  totalAmount: number;
  paymentCount: number;
  completedCount: number;
  totalCount: number;
  progressRate: number;
  extraMemberCount: number;
  status: MeetingRoomStatus;
  buttonText: string;
  participants: string[];
}

export const meetingRoomMockData: MeetingRoom[] = [
  {
    id: 1,
    category: '회식',
    title: 'C102 회식',
    subtitle: 'C102 뒷풀이',
    memberCount: 6,
    totalAmount: 180000,
    paymentCount: 2,
    completedCount: 5,
    totalCount: 6,
    progressRate: 75,
    extraMemberCount: 2,
    status: 'closed',
    buttonText: '종료하기',
    participants: ['지수', '민서', '도윤', '서연'],
  },
  {
    id: 2,
    category: '여행',
    title: 'C102 여행',
    subtitle: '경주월드',
    memberCount: 6,
    totalAmount: 156000,
    paymentCount: 3,
    completedCount: 6,
    totalCount: 6,
    progressRate: 100,
    extraMemberCount: 2,
    status: 'ready',
    buttonText: '종료하기',
    participants: ['지수', '태현', '윤아', '현우'],
  },
];
