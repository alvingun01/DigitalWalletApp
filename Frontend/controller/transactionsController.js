angular.module("walletApp").controller("transactionsController", function ($scope, httpService) {

    $scope.transactions = [];

    httpService.getAllTransactions().then(function (response) {
        $scope.transactions = response.data;
    })

    $scope.sell = function () {
        httpService.sell($scope.symbol, $scope.amount).then(function (response) {
            alert("Sold " + $scope.amount + " " + $scope.symbol + " successfully!");
            $scope.symbol = "";
            $scope.amount = "";
        })
    }
})