function getHtmlContent() {
    return `
        <!DOCTYPE html>
        <html lang="ko">
        <head>
            <meta charset="UTF-8">
            <style>
                body {
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    justify-content: center;
                    height: 100vh;
                    margin: 0;
                    background-color: #ffffff;
                    text-align: center;
                }
                h1 {
                    font-size: 50px;
                    font-weight: bold;
                    margin-bottom: 2px;
                }
                p {
                    font-size: 24px;
                    margin-top: 0px;
                }
            </style>
        </head>
        <body>
            <h1>FOCUS</h1>
            <p>시각장애인을 위한 배달 앱</p>
        </body>
        </html>
    `;
}
