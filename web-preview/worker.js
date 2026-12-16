const APK_URL =
  "https://github.com/Rafhz/Top-tv-app/releases/latest/download/TopTV.apk";

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname === "/tv" || url.pathname === "/apk" || url.pathname === "/download") {
      return Response.redirect(APK_URL, 302);
    }
    return env.ASSETS.fetch(request);
  },
};
