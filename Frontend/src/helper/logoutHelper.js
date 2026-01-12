import AsyncStorage from '@react-native-async-storage/async-storage';

let logoutCallback = null;

export const setLogoutHandler = cb => {
  logoutCallback = cb;
};

export const performLogout = async () => {
  await AsyncStorage.clear();

  if (logoutCallback) logoutCallback();
};
