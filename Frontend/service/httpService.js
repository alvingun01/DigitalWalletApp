angular.module("walletApp").factory("httpService", ['$http', function ($http) {
    return {
        login: function (username, password) {
            return $http.post('http://localhost:8080/api/auth/login', {
                username: username,
                password: password
            });
        },
        signup: function (username, password) {
            return $http.post('http://localhost:8080/api/auth/register', {
                username: username,
                password: password
            })
        },
        getTokensOfUser: function () {
            return $http.get('http://localhost:8080/api/wallets/portfolio');
        },
        buyToken: function (buyData) {
            return $http.post('http://localhost:8080/api/wallets/buy', {
                tokenSymbol: buyData.symbol,
                tokenId: buyData.id,
                usdAmount: buyData.amount
            });
        },
        logout: function () {
            return $http.post('http://localhost:8080/api/auth/logout', {});
        },
        getSymbols: function () {
            return $http.get('https://api.coingecko.com/api/v3/coins/list', {
                withCredentials: false
            });
        },
        transfer: function (transferData) {
            return $http.post('http://localhost:8080/api/wallets/transfer', {
                recipient: transferData.recipient,
                tokenSymbol: transferData.tokenSymbol,
                amount: transferData.amount
            });
        },
        getAllTransactions: function () {
            return $http.get('http://localhost:8080/api/wallets/transactions');
        },
        sell: function (symbol, amount) {
            return $http.post('http://localhost:8080/api/wallets/sell', {
                tokenSymbol: symbol,
                amount: amount
            });
        }
    };
}])