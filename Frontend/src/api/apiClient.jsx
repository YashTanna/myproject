// import axios from 'axios';
// import AsyncStorage from '@react-native-async-storage/async-storage';
// import { navigationRef } from '../helper/NavigationRef';
// import { performLogout } from '../helper/logoutHelper';
// // import config from 'react-native-config';

// const apiClient = axios.create({
//   baseURL: 'http://10.0.2.2:8080',
// });

// // const apiClient = axios.create({
// //   baseURL: 'https://honorifically-uncitied-aron.ngrok-free.dev',
// // });

// apiClient.interceptors.request.use(async config => {
//   const token = await AsyncStorage.getItem('token');

//   if (token) config.headers.Authorization = `Bearer ${token}`;

//   config.headers['Content-Type'] = 'application/json';

//   console.log(`Sending ${config.method.toUpperCase()} to ${config.url}`);

//   return config;
// });

// apiClient.interceptors.response.use(
//   response => response,
//   async error => {
//     const isLoginRequest = error.config.url.includes('/public/login');
//     if (error.response?.status === 401) {
//       if (isLoginRequest) {
//         // Just let the login page handle the 401 (show "Invalid Email/Password")
//         console.log('Login failed: Invalid credentials');
//       } else {
//         // This is a normal API call with a bad token
//         console.log('Token Expired or Invalid');
//         await performLogout();
//         navigationRef.current?.reset({
//           index: 0,
//           routes: [{ name: 'Login' }],
//         });
//       }
//     }
//     return Promise.reject(error);
//   },
// );

// export default apiClient;

import axios from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { navigationRef } from '../helper/NavigationRef';
import { performLogout } from '../helper/logoutHelper';

const apiClient = axios.create({
  baseURL: 'http://10.0.2.2:8080',
});

apiClient.interceptors.request.use(async config => {
  // MUST use 'data' to match your AuthContext and old naming
  const storedData = await AsyncStorage.getItem('data');

  if (storedData) {
    try {
      // Since AuthContext saves the whole object, we must parse it
      const parsed = JSON.parse(storedData);
      const token = parsed?.token;

      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch (error) {
      console.log('Token parsing error in apiClient:', error);
    }
  }

  config.headers['Content-Type'] = 'application/json';

  console.log(`Sending ${config.method.toUpperCase()} to ${config.url}`);

  return config;
});

apiClient.interceptors.response.use(
  response => response,
  async error => {
    const isLoginRequest = error.config.url.includes('/public/login');
    if (error.response?.status === 401) {
      if (isLoginRequest) {
        console.log('Login failed: Invalid credentials');
      } else {
        console.log('Token Expired or Invalid');
        await performLogout();
        navigationRef.current?.reset({
          index: 0,
          routes: [{ name: 'Login' }],
        });
      }
    }
    return Promise.reject(error);
  },
);

export default apiClient;
