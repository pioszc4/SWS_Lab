import { useEffect, useRef } from "react";
import api from "../api/axios";
import { useNavigate } from "react-router-dom";

// Lab 9: Google Client ID comes from restaurant-frontend/.env (VITE_GOOGLE_CLIENT_ID)
const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID;

export default function GoogleLoginButton() {
  const buttonRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const handleCredentialResponse = async (response) => {
      try {
        console.log("Google Response:", response);

        // response.credential is a JWT (Google ID token)
        const googleIdToken = response.credential;

        await api.post("/api/auth/google",
          {
            credential: googleIdToken
          });

        console.log("Logged in via Google");
        navigate("/restaurant"); // redirect after login

      } catch (err) {
        console.error("Google login failed", err);
      }
    };

    function renderButton() {
      if (!window.google || !buttonRef.current) return false;

      window.google.accounts.id.initialize({
        client_id: GOOGLE_CLIENT_ID,
        callback: handleCredentialResponse,
      });

      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: "outline",
        size: "large",
        text: "continue_with",
        shape: "rectangular",
        width: 240,
      });
      return true;
    }

    // The GSI script in index.html loads async, so it may not be ready on first render
    if (renderButton()) return;
    const timer = setInterval(() => {
      if (renderButton()) clearInterval(timer);
    }, 200);
    return () => clearInterval(timer);
  }, [navigate]);

  // Google renders the button in an iframe that ignores text-align, so center it with flex
  return <div ref={buttonRef} style={{ display: "flex", justifyContent: "center" }}></div>;
}
