import React from 'react';
import '../css/Login.css';
import { BACKEND_URL } from '../constants';

function Login() {
  localStorage.removeItem('companyId');
  return (
    <div className="Login">
      <img src="./onepmologo.png" />
      <button onClick={() => window.location.href = BACKEND_URL + 'oauth2/authorization/google'}>
        <img src="https://upload.wikimedia.org/wikipedia/commons/thumb/c/c1/Google_%22G%22_logo.svg/768px-Google_%22G%22_logo.svg.png" alt="Google Logo" />
        <p>Sign up with Google</p>
      </button>
    </div>
  )
}

export default Login