angular.module("walletApp", ["ngRoute"]).config(function ($routeProvider, $httpProvider) {
    $httpProvider.defaults.withCredentials = true;

    $routeProvider
        .when("/login", {
            templateUrl: "views/login.html",
            controller: "loginController"
        })
        .when("/signup", {
            templateUrl: "views/signup.html",
            controller: "signupController"
        })
        .when("/portfolio", {
            templateUrl: "views/portfolio.html",
            controller: "portfolioController"
        })
        .when("/buy", {
            templateUrl: "views/buy.html",
            controller: "buyController"
        })
        .when("/transfer", {
            templateUrl: "views/transfer.html",
            controller: "transferController"
        })
        .when("/transactions", {
            templateUrl: "views/transactions.html",
            controller: "transactionsController"
        })
        .when("/sell", {
            templateUrl: "views/sell.html",
            controller: "sellController"
        })
        .otherwise({ redirectTo: "/login" });
})