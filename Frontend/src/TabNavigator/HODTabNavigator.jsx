import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import LogoutScreen from '../screen/LogoutScreen';
import Icon from 'react-native-vector-icons/FontAwesome5';
import ProfileScreen from '../screen/ProfileScreen';
import { useAuth } from '../auth/AuthContext';
import LeaveApprovalScreen from '../screen/LeaveApprovalScreen';
import Ionicons from 'react-native-vector-icons/Ionicons';
import SalarySlipScreen from '../screen/SalarySlipScreen';

const Tab = createBottomTabNavigator();

const HODTabNavigator = () => {
  const { isOnlyEmployee } = useAuth();

  return (
    <Tab.Navigator
      initialRouteName="ApproveLeave"
      screenOptions={({ route }) => ({
        headerShown: false,
        tabBarIcon: ({ focused, color, size }) => {
          let iconName = '';
          if (route.name == 'ApproveLeave') iconName = 'home';
          else if (route.name == 'Profile') iconName = 'user';
          else if (route.name == 'SalarySlip')
            return (
              <Ionicons name="receipt-outline" size={size} color={color} />
            );

          return <Icon name={iconName} size={size} color={color} />;
        },
        tabBarActiveTintColor: '#007AFF',
        tabBarInactiveTintColor: '#ccc',
      })}
    >
      <Tab.Screen name="ApproveLeave" component={LeaveApprovalScreen} />
      <Tab.Screen name="SalarySlip" component={SalarySlipScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
};

export default HODTabNavigator;
