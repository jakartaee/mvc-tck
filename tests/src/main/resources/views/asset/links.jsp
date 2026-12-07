<!DOCTYPE html>
<html lang="en">
    <body>
        <span id="basePath">${mvc.basePath}</span>
        <a id="style" href="${mvc.asset('css/style.css')}">style</a>
        <a id="leadingSlash" href="${mvc.asset('/css/style.css')}">leading slash</a>
        <a id="logo" href="${mvc.asset('img/logo.png')}">logo</a>
        <a id="nested" href="${mvc.asset('js/lib/deep/script.js')}">nested</a>
        <a id="space" href="${mvc.asset('docs/read me.txt')}">space</a>
        <a id="missing" href="${mvc.asset('css/missing.css')}">missing</a>
        <a id="folder" href="${mvc.asset('css')}">folder</a>
    </body>
</html>
