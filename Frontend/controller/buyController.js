angular.module("walletApp").controller("buyController", ['$scope', '$location', '$timeout', 'httpService', function ($scope, $location, $timeout, httpService) {
    $scope.buy = {};
    $scope.symbols = [];
    $scope.showSuggestions = false;

    httpService.getSymbols().then(function (response) {
        console.log("Symbols loaded:", response.data ? response.data.length : 0);
        console.log(response.data);
        $scope.symbols = response.data || [];
    }).catch(function (error) {
        console.log("Error loading symbols:", error);
    });

    $scope.selectSymbol = function (s) {
        $scope.buy.symbol = s.symbol.toUpperCase();
        $scope.buy.id = s.id;
        $scope.showSuggestions = false;
    };

    $scope.hideSuggestions = function () {
        $timeout(function () {
            $scope.showSuggestions = false;
        }, 200);
    };

    $scope.backToPortfolio = function () {
        $location.path("/portfolio");
    };

    $scope.buyToken = function () {
        httpService.buyToken($scope.buy).then(function (response) {
            console.log("Buy success:", response);
            $location.path("/portfolio");
        }).catch(function (error) {
            console.log("Buy error:", error);
            alert("Transaction failed: " + (error.data && error.data.error ? error.data.error : "Unknown error"));
        });
    }
}])