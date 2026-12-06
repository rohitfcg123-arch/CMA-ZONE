import { initializeApp } from 'firebase/app';
import { getAuth, GoogleAuthProvider } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';

const firebaseConfig = {
  apiKey: 'AIzaSyAs2bFRi52IEv5bDDcZcaC7RWOM7crsgB8',
  authDomain: 'cma-zone.firebaseapp.com',
  projectId: 'cma-zone',
  storageBucket: 'cma-zone.firebasestorage.app',
  messagingSenderId: '284342252505',
  appId: '1:284342252505:web:fc8664023004ea63681fc8'
};

const app = initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);
export const googleProvider = new GoogleAuthProvider();