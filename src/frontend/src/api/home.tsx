const Home = () => {
    const googleLogin = () => {
        // Redirect to the backend for OAuth2 login
        window.location.href = 'http://localhost:8080/oauth2/authorization/google';
    };

    return (
        <div>
            <h2>Welcome</h2>
            <button onClick={googleLogin}>Log in with Google</button>
        </div>
    );
};

export default Home;
