import { View, StatusBar, ActivityIndicator } from 'react-native';
import LoginScreen from './screen/LoginScreen';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import AddLeaveScreen from './screen/LeaveRequestScreen';
import { AuthProvider, useAuth } from './auth/AuthContext';
import ChangePasswordScreen from './screen/ChangePasswordScreen';
import EmployeeDetailScreen from './screen/Admin/EmployeeDetailScreen';
import SubordinatesListScreen from './screen/SubordinatesListScreen';
import EditProfile from './screen/EditProfileScreen';
import EmployeeDrawerNavigator from './DrawerNavigator/EmployeeDrawerNavigator';
import HODDrawerNavigator from './DrawerNavigator/HODDrawerNavigator';
import HRDrawerNavigator from './DrawerNavigator/HRDrawerNavigator';
import AdminDrawerNavigator from './DrawerNavigator/Admindrawernavigator';

const Stack = createNativeStackNavigator();

const AuthStack = () => (
  <Stack.Navigator screenOptions={{ headerShown: false }}>
    <Stack.Screen name="Login" component={LoginScreen} />
  </Stack.Navigator>
);

const EmployeeStack = () => (
  <Stack.Navigator screenOptions={{ headerShown: false }}>
    <Stack.Screen
      name="EmployeeDrawerNavigator"
      component={EmployeeDrawerNavigator}
    />
    <Stack.Screen name="AddLeave" component={AddLeaveScreen} />
    <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} />
    <Stack.Screen name="SubordinatesList" component={SubordinatesListScreen} />
    <Stack.Screen name="EditProfile" component={EditProfile} />
  </Stack.Navigator>
);

const HODStack = () => (
  <Stack.Navigator screenOptions={{ headerShown: false }}>
    <Stack.Screen name="HODDrawerNavigator" component={HODDrawerNavigator} />
    <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} />
    <Stack.Screen name="SubordinatesList" component={SubordinatesListScreen} />
    <Stack.Screen name="EditProfile" component={EditProfile} />
  </Stack.Navigator>
);

const HRStack = () => (
  <Stack.Navigator screenOptions={{ headerShown: false }}>
    <Stack.Screen name="HRDrawerNavigator" component={HRDrawerNavigator} />
    <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} />
    <Stack.Screen name="SubordinatesList" component={SubordinatesListScreen} />
    <Stack.Screen name="EditProfile" component={EditProfile} />
  </Stack.Navigator>
);

const AdminStack = () => (
  <Stack.Navigator screenOptions={{ headerShown: false }}>
    <Stack.Screen
      name="AdminDrawerNavigator"
      component={AdminDrawerNavigator}
    />
    <Stack.Screen name="EmployeeDetail" component={EmployeeDetailScreen} />
    <Stack.Screen name="SubordinatesList" component={SubordinatesListScreen} />
    <Stack.Screen name="ChangePassword" component={ChangePasswordScreen} />
    <Stack.Screen name="EditProfile" component={EditProfile} />
    {/* Admin-only screens */}
  </Stack.Navigator>
);

function AppNavigator() {
  const { isLoggedIn, isLoading, roles } = useAuth();

  if (isLoading) {
    return (
      <View style={{ flex: 1, justifyContent: 'center', alignItems: 'center' }}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  if (!isLoggedIn) {
    return <AuthStack />;
  }

  // Role-based authorization
  if (roles.includes('ADMIN')) return <AdminStack />;
  if (roles.includes('HR')) return <HRStack />;
  if (roles.includes('HOD')) return <HODStack />;

  return <EmployeeStack />;
}

const App = () => {
  return (
    <AuthProvider>
      <StatusBar backgroundColor="#fff" barStyle="dark-content" />
      <NavigationContainer>
        <AppNavigator />
      </NavigationContainer>
    </AuthProvider>
  );
};

export default App;
