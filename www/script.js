const helloButton = document.querySelector("#hello-button");
const message = document.querySelector("#message");

helloButton.addEventListener("click", async () => {
  if (!window.Capacitor || window.Capacitor.getPlatform() !== "android") {
    message.textContent = "A reprodução dos vídeos está disponível no aplicativo Android.";
    return;
  }

  helloButton.disabled = true;
  message.textContent = "";
  try {
    await window.Capacitor.Plugins.OutdoorPlayer.start();
  } catch (error) {
    console.error("Não foi possível iniciar a reprodução:", error);
    message.textContent = "Não foi possível iniciar a reprodução dos vídeos.";
  } finally {
    helloButton.disabled = false;
  }
});
